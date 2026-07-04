package com.autopilot.service.deployment.v5.runtime.verification.engine;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Component
public class PuppeteerVerificationRunner {

    private static final String SCRIPT_DIR = System.getProperty("user.home") + "/.autopilot-puppeteer";

    public PuppeteerResult run(String accessUrl, String basePath) {
        System.out.println("🌐 PuppeteerVerificationRunner — Running browser-level diagnostics for: " + accessUrl);

        try {
            setupPuppeteerEnvironment();

            String scriptPath = SCRIPT_DIR + "/validate.js";
            String resultFile = SCRIPT_DIR + "/result-" + UUID.randomUUID() + ".json";

            ProcessBuilder pb = new ProcessBuilder("node", scriptPath, accessUrl, resultFile, basePath);
            pb.directory(new File(SCRIPT_DIR));
            pb.redirectErrorStream(true);
            Process p = pb.start();

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println("[PUPPETEER] " + line);
                }
            }

            int exitCode = p.waitFor();

            File resFile = new File(resultFile);
            if (resFile.exists()) {
                ObjectMapper mapper = new ObjectMapper();
                PuppeteerResult result = mapper.readValue(resFile, PuppeteerResult.class);
                resFile.delete();
                return result;
            } else {
                PuppeteerResult errorResult = new PuppeteerResult();
                errorResult.setNavigationError("Puppeteer did not generate a result file. Exit code: " + exitCode);
                return errorResult;
            }

        } catch (Exception e) {
            System.err.println("❌ Failed to run Puppeteer: " + e.getMessage());
            PuppeteerResult errorResult = new PuppeteerResult();
            errorResult.setNavigationError("Exception running Puppeteer: " + e.getMessage());
            return errorResult;
        }
    }

    private void setupPuppeteerEnvironment() throws Exception {
        Path dir = Paths.get(SCRIPT_DIR);
        if (!Files.exists(dir)) {
            Files.createDirectories(dir);
        }

        Path packageJson = dir.resolve("package.json");
        if (!Files.exists(packageJson)) {
            Files.writeString(packageJson, "{ \"name\": \"autopilot-validator\", \"dependencies\": { \"puppeteer\": \"^21.0.0\" } }");
            
            System.out.println("📦 Installing Puppeteer in " + SCRIPT_DIR + " (This may take a minute...)");
            ProcessBuilder pb = new ProcessBuilder("npm", "install");
            pb.directory(dir.toFile());
            Process p = pb.start();
            p.waitFor();
        }

        Path scriptPath = dir.resolve("validate.js");
        String script = """
                const puppeteer = require('puppeteer');
                const fs = require('fs');
                const args = process.argv.slice(2);
                const targetUrl = args[0];
                const resultFile = args[1];
                const basePath = args[2];

                if (!targetUrl || !resultFile) {
                  console.error('Usage: node validate.js <url> <resultFile> <basePath>');
                  process.exit(1);
                }

                (async () => {
                  const browser = await puppeteer.launch({
                    headless: 'new',
                    args: ['--no-sandbox', '--disable-setuid-sandbox', '--disable-web-security']
                  });
                  const page = await browser.newPage();
                  const consoleErrors = [];
                  const requests = [];
                  let pageStatus = null;
                  let navigationError = null;

                  page.on('pageerror', err => {
                    consoleErrors.push({ type: 'JS_EXCEPTION', message: err.toString() });
                  });

                  page.on('console', msg => {
                    if (msg.type() === 'error') {
                      consoleErrors.push({ type: 'CONSOLE_ERROR', message: msg.text() });
                    }
                  });

                  page.on('requestfailed', request => {
                    requests.push({
                      url: request.url(),
                      resourceType: request.resourceType(),
                      failed: true,
                      failureMessage: request.failure() ? request.failure().errorText : 'Unknown',
                      status: null
                    });
                  });

                  page.on('response', response => {
                    const request = response.request();
                    const status = response.status();
                    const url = response.url();
                    
                    if (url === targetUrl || url === targetUrl + '/' || url.replace(/\\/+$/, '') === targetUrl.replace(/\\/+$/, '')) {
                      pageStatus = status;
                    }
                    
                    requests.push({
                      url: url,
                      resourceType: request.resourceType(),
                      failed: status >= 400,
                      status: status
                    });
                  });

                  try {
                    await page.goto(targetUrl, { waitUntil: 'domcontentloaded', timeout: 15000 });
                    // Wait 2 seconds for hydration and initial requests to settle
                    await new Promise(resolve => setTimeout(resolve, 2000));
                  } catch (e) {
                    navigationError = e.message;
                  }

                  const finalUrl = page.url();
                  await browser.close();

                  const output = {
                    finalUrl: finalUrl,
                    pageStatus: pageStatus,
                    navigationError: navigationError,
                    requests: requests,
                    consoleErrors: consoleErrors
                  };

                  fs.writeFileSync(resultFile, JSON.stringify(output, null, 2));
                  process.exit(0);
                })();
                """;
        
        Files.writeString(scriptPath, script);
    }
}
