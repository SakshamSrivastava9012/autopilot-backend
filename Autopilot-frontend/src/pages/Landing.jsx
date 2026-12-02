import { useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Rocket, ShieldCheck, Server, Globe, Cpu, ArrowRight,
  Terminal, ChevronDown, Activity, Cloud
} from 'lucide-react';
import './Landing.css';

export default function Landing() {
  const [activeFaq, setActiveFaq] = useState(null);

  const toggleFaq = (idx) => {
    setActiveFaq(activeFaq === idx ? null : idx);
  };

  return (
    <div className="landing-page">
      {/* Hero Section */}
      <section className="hero-section">
        <div className="container text-center">
          <div className="hero-badge animate-fade-in-up">
            <ShieldCheck size={14} /> Next-Generation Automated Cloud Ops Platform
          </div>

          <h1 className="heading-xl hero-title animate-fade-in-up stagger-1">
            Push code to GitHub. <br />
            <span className="text-gradient">Autopilot handles the rest.</span>
          </h1>

          <p className="hero-subtitle text-secondary animate-fade-in-up stagger-2">
            Zero-config AWS deployment engine. Connect your repository to automatically detect framework specifications, build Docker ECR images, provision Terraform infrastructure, and deploy secure container instances in under 60 seconds.
          </p>

          <div className="hero-cta animate-fade-in-up stagger-3">
            <Link to="/register" className="btn btn-primary btn-xl">
              <Rocket size={20} /> Launch Free Service
            </Link>
            <a href="#how-it-works" className="btn btn-secondary btn-xl">
              <Terminal size={18} /> View Pipeline Specs
            </a>
          </div>

          {/* Interactive Simulation Terminal Mockup */}
          <div className="hero-terminal-mockup card animate-fade-in-up stagger-4">
            <div className="mockup-header">
              <div className="terminal-dots">
                <span className="dot dot-red" />
                <span className="dot dot-yellow" />
                <span className="dot dot-green" />
              </div>
              <span className="mockup-title font-mono">autopilot-deploy-pipeline --repo=github.com/org/app</span>
            </div>

            <div className="mockup-body font-mono">
              <div className="mockup-line active">
                <span className="mockup-time">[00:01]</span>
                <span className="mockup-stage">[GIT_CLONE]</span>
                <span>Cloning repository... GitHub authentication verified.</span>
              </div>
              <div className="mockup-line active">
                <span className="mockup-time">[00:03]</span>
                <span className="mockup-stage text-cyan">[AI_INTELLIGENCE]</span>
                <span>Detected Spring Boot + PostgreSQL + Redis dependencies.</span>
              </div>
              <div className="mockup-line active">
                <span className="mockup-time">[00:12]</span>
                <span className="mockup-stage text-violet">[DOCKER_ECR]</span>
                <span>Built container image tag & pushed to Amazon ECR repository.</span>
              </div>
              <div className="mockup-line active">
                <span className="mockup-time">[00:28]</span>
                <span className="mockup-stage text-amber">[TERRAFORM]</span>
                <span>Executing terraform apply. EC2 t3.micro & RDS provisioned.</span>
              </div>
              <div className="mockup-line line-success">
                <span className="mockup-time">[00:44]</span>
                <span className="mockup-stage text-success">[LIVE]</span>
                <span>Container active at http://ec2-13-233-140-12.ap-south-1.compute.amazonaws.com</span>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Feature Grid */}
      <section className="section" id="features">
        <div className="container">
          <div className="text-center" style={{ marginBottom: 60 }}>
            <span className="badge badge-info" style={{ marginBottom: 12 }}>Engine Capabilities</span>
            <h2 className="heading-lg">Engineered for Developer Speed & Security</h2>
            <p className="text-muted" style={{ maxWidth: 600, margin: '12px auto 0' }}>
              Built with cloud security standards, dynamic IAM role routing, and automated infrastructure destruction to eliminate billing leakage.
            </p>
          </div>

          <div className="features-grid">
            <div className="feature-card card card-interactive">
              <div className="feature-icon"><Cloud size={24} /></div>
              <h3>BYOC Credentials Routing</h3>
              <p>
                Choose Managed Mode or Bring Your Own Cloud (BYOC). Autopilot securely assumes customer IAM roles via AWS STS temporary credentials.
              </p>
            </div>

            <div className="feature-card card card-interactive">
              <div className="feature-icon cyan"><Cpu size={24} /></div>
              <h3>AI Config Intelligence</h3>
              <p>
                Scans source code to automatically determine framework runtimes, environment secrets, build scripts, PostgreSQL/MySQL dependencies, and cache clusters.
              </p>
            </div>

            <div className="feature-card card card-interactive">
              <div className="feature-icon success"><Activity size={24} /></div>
              <h3>Automated Terraform Teardown</h3>
              <p>
                Zero leftover resources. Deleting a deployment asynchronously executes <code>terraform destroy -auto-approve</code> to prevent orphan AWS charges.
              </p>
            </div>

            <div className="feature-card card card-interactive">
              <div className="feature-icon violet"><Terminal size={24} /></div>
              <h3>Real-Time SSE Log Streaming</h3>
              <p>
                Monitor build progress live via Redis Pub/Sub powered Server-Sent Events (SSE). Replays historical catch-up logs instantly.
              </p>
            </div>
          </div>
        </div>
      </section>

      {/* How It Works */}
      <section className="section" id="how-it-works" style={{ background: 'rgba(13, 14, 18, 0.4)' }}>
        <div className="container">
          <div className="text-center" style={{ marginBottom: 60 }}>
            <span className="badge badge-info" style={{ marginBottom: 12 }}>Automation Pipeline</span>
            <h2 className="heading-lg">From Commit to AWS Live Instance</h2>
          </div>

          <div className="pipeline-steps-grid">
            {[
              { num: '01', title: 'Connect Repository', desc: 'Provide your GitHub repository URL. Autopilot clones and parses structure safely.' },
              { num: '02', title: 'AI Spec Detection', desc: 'Smart scanners discover build commands, environment variables, and database engines.' },
              { num: '03', title: 'Terraform & ECR', desc: 'Infrastructure as Code provisions AWS EC2, RDS, and ECR containers automatically.' },
              { num: '04', title: 'Live Container URL', desc: 'Amazon SSM Agent deploys the container and returns a public URL with zero manual config.' },
            ].map((step, i) => (
              <div key={i} className="pipeline-step-card card">
                <span className="pipeline-num">{step.num}</span>
                <h4>{step.title}</h4>
                <p>{step.desc}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* FAQ Accordion */}
      <section className="section" id="faq">
        <div className="container container-narrow">
          <div className="text-center" style={{ marginBottom: 48 }}>
            <h2 className="heading-lg">Frequently Asked Questions</h2>
          </div>

          <div className="faq-list">
            {[
              { q: 'How does BYOC (Bring Your Own Cloud) work?', a: 'Autopilot requests temporary credentials from AWS STS using your provided IAM Role ARN. Your root credentials remain untouched and secured.' },
              { q: 'What happens when I delete a deployment?', a: 'Autopilot runs terraform destroy in a background thread to tear down EC2 instances, security groups, RDS databases, and secrets to eliminate billing leakage.' },
              { q: 'Which frameworks are supported?', a: 'Any application that can run in a container! Java Spring Boot, Node.js / Next.js, Python FastAPI/Django, Go, Rust, and static sites are auto-detected.' },
            ].map((item, idx) => (
              <div key={idx} className={`faq-item card ${activeFaq === idx ? 'open' : ''}`} onClick={() => toggleFaq(idx)}>
                <div className="faq-question">
                  <span>{item.q}</span>
                  <ChevronDown size={16} className={`faq-chevron ${activeFaq === idx ? 'open' : ''}`} />
                </div>
                {activeFaq === idx && (
                  <div className="faq-answer animate-fade-in">
                    <p>{item.a}</p>
                  </div>
                )}
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Bottom CTA Banner */}
      <section className="section cta-section">
        <div className="container text-center">
          <div className="cta-card card">
            <h2 className="heading-lg" style={{ marginBottom: 12 }}>
              Ready to automate your AWS deployments?
            </h2>
            <p className="text-muted" style={{ maxWidth: 500, margin: '0 auto 28px' }}>
              Launch your first deployment in less than 60 seconds.
            </p>
            <Link to="/register" className="btn btn-primary btn-xl">
              Get Started Now <ArrowRight size={18} />
            </Link>
          </div>
        </div>
      </section>
    </div>
  );
}
