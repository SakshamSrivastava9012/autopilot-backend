package com.autopilot.service.deployment.v5.runtime.preparation;

import java.util.ArrayList;
import java.util.List;

/**
 * Filesystem Preparation Module.
 * Automatically determines writable paths, verifies existence, ownership,
 * permissions, and repairs ownership safely using least privilege.
 */
public class FilesystemPreparation {

    public List<String> prepare(String image, String volumeName, String mountDir, String containerName) {
        List<String> cmds = new ArrayList<>();
        cmds.add("echo '=== Running Filesystem Preparation Module ==='");

        // Inspect the container's configured user/UID
        cmds.add("TARGET_UID=$(docker run --rm --entrypoint sh " + image + " -c 'id -u' 2>/dev/null || echo '')");
        cmds.add("TARGET_GID=$(docker run --rm --entrypoint sh " + image + " -c 'id -g' 2>/dev/null || echo '')");
        cmds.add("if [ -z \"$TARGET_UID\" ]; then");
        cmds.add("  INSPECT_USER=$(docker inspect -f '{{.Config.User}}' " + image + " 2>/dev/null || echo '0')");
        cmds.add("  if [ -z \"$INSPECT_USER\" ]; then");
        cmds.add("    TARGET_UID=\"0\"");
        cmds.add("    TARGET_GID=\"0\"");
        cmds.add("  elif echo \"$INSPECT_USER\" | grep -q '^[0-9]'; then");
        cmds.add("    TARGET_UID=$(echo \"$INSPECT_USER\" | cut -d: -f1)");
        cmds.add("    TARGET_GID=$(echo \"$INSPECT_USER\" | cut -d: -f2)");
        cmds.add("    if [ -z \"$TARGET_GID\" ] || [ \"$TARGET_GID\" = \"$TARGET_UID\" ]; then TARGET_GID=\"$TARGET_UID\"; fi");
        cmds.add("  elif [ \"$INSPECT_USER\" = \"appuser\" ]; then");
        cmds.add("    TARGET_UID=\"999\"");
        cmds.add("    TARGET_GID=\"999\"");
        cmds.add("  elif [ \"$INSPECT_USER\" = \"node\" ]; then");
        cmds.add("    TARGET_UID=\"1000\"");
        cmds.add("    TARGET_GID=\"1000\"");
        cmds.add("  else");
        cmds.add("    TARGET_UID=\"0\"");
        cmds.add("    TARGET_GID=\"0\"");
        cmds.add("  fi");
        cmds.add("fi");
        cmds.add("echo \"Resolved container UID: $TARGET_UID, GID: $TARGET_GID\"");

        if (volumeName != null && mountDir != null) {
            cmds.add("echo \"Preparing volume mount " + volumeName + " for destination " + mountDir + "...\"");
            cmds.add("docker volume create --driver local " + volumeName + " 2>/dev/null || true");

            cmds.add("VOL_PATH=$(docker volume inspect -f '{{.Mountpoint}}' " + volumeName + " 2>/dev/null || echo '')");
            cmds.add("if [ ! -z \"$VOL_PATH\" ]; then");
            cmds.add("  echo \"Volume path on host: $VOL_PATH\";");
            cmds.add("  chown -R $TARGET_UID:$TARGET_GID \"$VOL_PATH\" 2>/dev/null || true;");
            cmds.add("  chmod -R 770 \"$VOL_PATH\" 2>/dev/null || true;");
            cmds.add("fi");

            // Verification step: Run a small container to verify the runtime user can write to the mount directory
            cmds.add("echo \"Verifying write permissions for UID $TARGET_UID on " + mountDir + "...\"");
            cmds.add("docker run --rm -u $TARGET_UID -v " + volumeName + ":" + mountDir + " busybox touch " + mountDir + "/.write_test 2>/dev/null && echo '✅ Filesystem write test passed' || { echo '❌ Runtime user cannot write to " + mountDir + "'; exit 1; }");
            cmds.add("docker run --rm -u $TARGET_UID -v " + volumeName + ":" + mountDir + " busybox rm -f " + mountDir + "/.write_test 2>/dev/null || true");
        }

        return cmds;
    }
}
