import React, { useState, useEffect } from 'react';
import { asset } from '../utils/assets';
import { sounds } from '../utils/audio';
import { 
  Smartphone, 
  ShieldCheck, 
  ShieldAlert, 
  Globe, 
  Terminal, 
  FileText, 
  Zap, 
  ExternalLink, 
  Maximize2, 
  X, 
  ChevronLeft, 
  ChevronRight, 
  CheckCircle2, 
  Lock, 
  Cpu, 
  Eye, 
  Radio
} from 'lucide-react';

interface AppScreen {
  id: string;
  title: string;
  subtitle: string;
  category: 'core' | 'threat' | 'browser' | 'forensics';
  categoryLabel: string;
  filename: string;
  badge: string;
  badgeColor: string;
  summary: string;
  features: string[];
  techSpecs: {
    mitre: string;
    engine: string;
    latency: string;
    protocol: string;
  };
}

const APP_SCREENS: AppScreen[] = [
  {
    id: 'dashboard',
    title: 'Sentinel Core Dashboard',
    subtitle: 'Real-Time Endpoint Health & Attack Surface Radar',
    category: 'core',
    categoryLabel: 'Core Sentinel',
    filename: 'vex_mobile_dashboard.png',
    badge: 'DEVICE RISK: SAFE',
    badgeColor: 'bg-emerald-500/20 text-emerald-400 border-emerald-500/40',
    summary: 'The primary command center of VEX CyberGuard on Android. Continuously tracks system vulnerability posture and coordinates 8 autonomous threat scanners.',
    features: [
      'Real-time overall Device Health Score (SAFE / AT RISK / QUARANTINE)',
      '8 Vector Defense Matrix: Quick Scan, APK Check, QR Check, AI Photos Check, AI Video Check, No Metadata Check, USB/OTG Check',
      'Dynamic single-tap Neural Deep Scan trigger',
      'Instant SOC alert link & telemetry broadcaster'
    ],
    techSpecs: {
      mitre: 'T1636 / T1437',
      engine: 'Drebin RF + eBPF Probes',
      latency: '< 15 ms',
      protocol: 'OkHttp Streaming / Decoupled SQLite'
    }
  },
  {
    id: 'threat_blocked',
    title: 'Zero-Trust Shield Intercept',
    subtitle: 'Autonomous Red-Alert Quarantine & Exploit Neutralization',
    category: 'threat',
    categoryLabel: 'Threat Interception',
    filename: 'vex_threat_intercept.png',
    badge: 'MALICIOUS SITE BLOCKED',
    badgeColor: 'bg-red-500/20 text-red-400 border-red-500/40',
    summary: 'Active defense in action. When an untrusted, phishing, or predatory malware payload attempts execution, VEX Shield triggers instant SYSTEM_ALERT_WINDOW containment.',
    features: [
      'High-contrast Red Alert Warning Shield with threat score calculation (Score: 60+ Quarantine)',
      'Sub-millisecond packet drop and controlled honeypot deflection',
      'Complete domain and payload hash logging to decentralized blocklist',
      'Clear user explanation with single-tap safe return navigation'
    ],
    techSpecs: {
      mitre: 'T1204 (User Execution)',
      engine: 'SYSTEM_ALERT_WINDOW + pHash Matrix',
      latency: '2.8 ms Drop',
      protocol: 'Encrypted DNS + Canary Interceptor'
    }
  },
  {
    id: 'browser_launchpad',
    title: 'VEX Private Browser (VB)',
    subtitle: 'Ephemeral Web Sandbox with Zero Identity Leakage',
    category: 'browser',
    categoryLabel: 'Private Browser',
    filename: 'vex_browser_launchpad.png',
    badge: 'ZERO-TRACKING SANDBOX',
    badgeColor: 'bg-cyan-500/20 text-cyan-400 border-cyan-500/40',
    summary: 'A completely hardened, isolated browser environment engineered specifically to prevent drive-by downloads, CamPhishing links, and persistent browser fingerprinting.',
    features: [
      'Zero Login Required: Total ephemeral guest session with no account linkages',
      'Bypass OS Permissions: Blocks camera, microphone, and clipboard spying traps',
      'Built-in Active Malware Blocker with zero-delay threat signature matching',
      'Auto-Purge On Exit: Cryptographically destroys all caches upon tab dismissal'
    ],
    techSpecs: {
      mitre: 'T1512 / T1437',
      engine: 'Isolated WebKit Runtime + AdGuard Encrypted DNS',
      latency: '< 10 ms Check',
      protocol: 'DoH (DNS-over-HTTPS) + Ephemeral Storage'
    }
  },
  {
    id: 'exploit_battery',
    title: 'Live Security Test Battery',
    subtitle: 'In-App Threat Simulation & Verification Benchmarks',
    category: 'threat',
    categoryLabel: 'Threat Interception',
    filename: 'vex_exploit_test_battery.png',
    badge: 'RED-TEAM TEST BENCH',
    badgeColor: 'bg-amber-500/20 text-amber-400 border-amber-500/40',
    summary: 'Built-in security laboratory allowing users and jury evaluators to test live attack payloads, test phishing URLs, and verify instantaneous defense execution.',
    features: [
      'One-tap Phishing Trigger test button to simulate deceptive banking login portals',
      'Controlled Drive-by Malware download simulation for quarantine validation',
      'Sandboxed quick launch targets (DuckDuckGo, Wikipedia, Safe portals)',
      'Deterministic pass/fail defense feedback with exact forensic telemetry'
    ],
    techSpecs: {
      mitre: 'T1204.001 (Malicious Link)',
      engine: 'Simulated Exploit Injection Vector',
      latency: '< 5 ms Feedback',
      protocol: 'Local Loopback Honeypot Intercept'
    }
  },
  {
    id: 'reports',
    title: 'Forensic Telemetry Stream',
    subtitle: 'Explainable AI (XAI) Audit Trail & Incident History',
    category: 'forensics',
    categoryLabel: 'Security Forensics',
    filename: 'vex_incident_reports.png',
    badge: 'AUDIT LOG: IMMUTABLE',
    badgeColor: 'bg-blue-500/20 text-blue-400 border-blue-500/40',
    summary: 'Comprehensive chronological audit trail documenting all intercepted probes, malware scans, and deepfake verification requests with transparent XAI reasoning.',
    features: [
      'Real-time incident log stream with microsecond timestamps and event IDs',
      'Automated threat categorization (Phishing, BadUSB, APK Anomaly, Deepfake)',
      'Explainable AI natural language summary translating binary flags to human insights',
      'Direct exportable forensic records for enterprise SIEM / SOC ingestion'
    ],
    techSpecs: {
      mitre: 'MITRE Enterprise Matrix v14',
      engine: 'FastAPI /events Stream + SQLite Local DB',
      latency: 'Instant Async',
      protocol: 'Structured JSON Telemetry'
    }
  },
  {
    id: 'scan_engine',
    title: 'Deep Neural Scan Engine',
    subtitle: 'Continuous Multi-Vector Background Audit Engine',
    category: 'core',
    categoryLabel: 'Core Sentinel',
    filename: 'vex_scan_engine.png',
    badge: '32% NEURAL AUDIT ACTIVE',
    badgeColor: 'bg-indigo-500/20 text-indigo-400 border-indigo-500/40',
    summary: 'The active deep auditing screen of VEX CyberGuard. Analyzes device storage, loaded memory buffers, and running packages using deep neural classifiers.',
    features: [
      'Visual glowing V-Shield cyber scanner with real-time audit progress percentage',
      'Four-stage pipeline dock: Scan -> Detect -> Analyze -> Protect',
      'Non-blocking background worker leveraging Android WorkManager & Coroutines',
      'Automatic hardware-accelerated MesoNet & Drebin model invocation'
    ],
    techSpecs: {
      mitre: 'T1082 (System Info Discovery)',
      engine: 'MesoNet meso4 + Coroutine Threadpool',
      latency: '< 80 ms Inference',
      protocol: 'Android NDK / TFLite Accelerated'
    }
  },
  {
    id: 'browser_search',
    title: 'Encrypted Sandboxed Search',
    subtitle: 'Anti-Fingerprinting Cyber Threat Intelligence Search',
    category: 'browser',
    categoryLabel: 'Private Browser',
    filename: 'vex_browser_search.png',
    badge: 'DOH ENCRYPTED',
    badgeColor: 'bg-teal-500/20 text-teal-400 border-teal-500/40',
    summary: 'Integrated DuckDuckGo privacy search engine operating inside the VEX sandboxed perimeter. Completely immune to ISP tracking and predatory ad injectors.',
    features: [
      'Zero search history retention with encrypted HTTPS transport',
      'Pre-filters search result links through the VEX malicious URL scoring pipeline',
      'Header stripping to eliminate Android device hardware identifier leaks',
      'Built-in search query sanitizer neutralizing malicious URL redirections'
    ],
    techSpecs: {
      mitre: 'T1437 / T1071',
      engine: 'Hardened WebView with Custom WebClient',
      latency: '< 12 ms Filter',
      protocol: 'TLS 1.3 + DoH Resolver'
    }
  },
  {
    id: 'browser_purged',
    title: 'Instant Privacy Memory Wipe',
    subtitle: 'Cryptographic Ephemeral Storage Flush',
    category: 'browser',
    categoryLabel: 'Private Browser',
    filename: 'vex_browser_purged.png',
    badge: '100% PURGED',
    badgeColor: 'bg-emerald-500/20 text-emerald-400 border-emerald-500/40',
    summary: 'Verification screen confirming complete destruction of all volatile browser memory, session tokens, cookies, and local database cache after browsing.',
    features: [
      'Zero residual storage footprint guaranteed on device disk',
      'Overwrites SQLite temporary cache pages with zeroed entropy blocks',
      'Clears system clipboard if sensitive URLs were copied',
      'Instant reset of the ephemeral sandbox for the next secure browsing session'
    ],
    techSpecs: {
      mitre: 'Anti-Forensics Sanitization',
      engine: 'Cryptographic Memory Zeroization',
      latency: '< 2 ms Teardown',
      protocol: 'Native OS Sandbox Teardown'
    }
  }
];

export const AppShowcase: React.FC = () => {
  const [selectedCategory, setSelectedCategory] = useState<string>('all');
  const [activeScreenIndex, setActiveScreenIndex] = useState<number>(0);
  const [lightboxOpen, setLightboxOpen] = useState<boolean>(false);
  const [lightboxIndex, setLightboxIndex] = useState<number>(0);

  // Filtered screens based on active category
  const filteredScreens = selectedCategory === 'all' 
    ? APP_SCREENS 
    : APP_SCREENS.filter(s => s.category === selectedCategory);

  const activeScreen = APP_SCREENS[activeScreenIndex];

  // Handle keyboard navigation in lightbox
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (!lightboxOpen) return;
      if (e.key === 'Escape') {
        setLightboxOpen(false);
      } else if (e.key === 'ArrowRight') {
        setLightboxIndex((prev) => (prev + 1) % APP_SCREENS.length);
        sounds.playClick(650, 0.02);
      } else if (e.key === 'ArrowLeft') {
        setLightboxIndex((prev) => (prev - 1 + APP_SCREENS.length) % APP_SCREENS.length);
        sounds.playClick(650, 0.02);
      }
    };

    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [lightboxOpen]);

  const openLightbox = (index: number) => {
    setLightboxIndex(index);
    setLightboxOpen(true);
    sounds.playClick(850, 0.04);
  };

  return (
    <section id="app-showcase" className="relative py-24 bg-[#06080D] border-b-2 border-[#1E293B] overflow-hidden">
      {/* Background Cyber Accents */}
      <div className="absolute inset-0 bg-cyber-grid opacity-15 pointer-events-none" />
      <div className="absolute top-1/3 left-1/4 w-[600px] h-[600px] bg-blue-600/10 rounded-full blur-[140px] pointer-events-none" />
      <div className="absolute bottom-1/4 right-1/4 w-[500px] h-[500px] bg-emerald-600/10 rounded-full blur-[130px] pointer-events-none" />

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 relative z-10">
        
        {/* Section Header */}
        <div className="flex flex-col items-center text-center space-y-4 mb-14">
          <div className="inline-flex items-center gap-2 px-3.5 py-1.5 rounded-xl bg-blue-500/15 border-2 border-blue-500 text-blue-400 font-mono text-xs font-bold tracking-wider shadow-solid-blue">
            <Smartphone className="w-4 h-4" />
            <span>AUTHENTIC ANDROID APP CAPTURES</span>
          </div>

          <h2 className="text-3xl sm:text-5xl font-heading font-black text-white tracking-tight">
            Inside The <span className="text-transparent bg-clip-text bg-gradient-to-r from-blue-400 via-indigo-300 to-emerald-400">VEX Mobile Suite</span>
          </h2>

          <p className="max-w-2xl text-slate-300 text-sm sm:text-base leading-relaxed">
            Tested on physical devices and evaluated live before the jury panel at <strong className="text-white">BPUT Hackathon 2026</strong>. 
            Inspect real screen captures of our zero-trust endpoint sentinel, private ephemeral browser, and autonomous threat quarantine engine.
          </p>

          {/* Category Tabs */}
          <div className="flex flex-wrap items-center justify-center gap-2 pt-4">
            {[
              { id: 'all', label: 'All Screens (8)' },
              { id: 'core', label: 'Sentinel Core (2)' },
              { id: 'threat', label: 'Threat Interception (2)' },
              { id: 'browser', label: 'VEX Private Browser (3)' },
              { id: 'forensics', label: 'Security Forensics (1)' },
            ].map(tab => (
              <button
                key={tab.id}
                onClick={() => {
                  setSelectedCategory(tab.id);
                  sounds.playClick(600, 0.02);
                }}
                className={`px-4 py-2 rounded-xl font-mono text-xs font-bold transition-all ${
                  selectedCategory === tab.id
                    ? 'bg-blue-600 text-white border-2 border-blue-400 shadow-solid-blue'
                    : 'bg-[#0B0F19] text-slate-400 border-2 border-[#1E293B] hover:text-white hover:border-slate-700'
                }`}
              >
                {tab.label}
              </button>
            ))}
          </div>
        </div>

        {/* FEATURED SPOTLIGHT: Interactive Side-by-Side View */}
        <div className="mb-20 bg-[#0B0F1A] border-2 border-[#1E293B] rounded-2xl p-6 sm:p-10 shadow-2xl relative overflow-hidden">
          <div className="grid grid-cols-1 lg:grid-cols-12 gap-8 lg:gap-12 items-center">
            
            {/* Left: Interactive Phone Chassis Preview */}
            <div className="lg:col-span-5 flex flex-col items-center">
              
              {/* Smartphone Frame */}
              <div className="relative group cursor-pointer" onClick={() => openLightbox(activeScreenIndex)}>
                {/* Outer Chassis */}
                <div className="w-[280px] sm:w-[310px] h-[570px] sm:h-[630px] rounded-[44px] bg-[#0A0E1A] p-3.5 border-4 border-slate-700 shadow-2xl relative transition-all duration-300 group-hover:border-blue-500 group-hover:shadow-[0_0_35px_rgba(59,130,246,0.3)]">
                  
                  {/* Camera Punch Hole */}
                  <div className="absolute top-6 left-1/2 -translate-x-1/2 w-4 h-4 bg-black rounded-full border border-slate-800 z-30 flex items-center justify-center">
                    <div className="w-1.5 h-1.5 bg-[#0F172A] rounded-full" />
                  </div>

                  {/* Speaker Grill */}
                  <div className="absolute top-3.5 left-1/2 -translate-x-1/2 w-14 h-1 bg-slate-800 rounded-full z-30" />

                  {/* Screen Bezel & Display */}
                  <div className="w-full h-full rounded-[34px] overflow-hidden bg-black relative border border-slate-800 flex items-center justify-center">
                    <img
                      src={asset(`/images/app_screens/${activeScreen.filename}`)}
                      alt={activeScreen.title}
                      className="w-full h-full object-cover object-top transition-transform duration-500 group-hover:scale-105"
                      loading="eager"
                    />

                    {/* Hover Zoom Overlay */}
                    <div className="absolute inset-0 bg-blue-950/60 backdrop-blur-[2px] opacity-0 group-hover:opacity-100 transition-opacity flex flex-col items-center justify-center gap-3 text-white">
                      <div className="w-12 h-12 rounded-full bg-blue-600 border-2 border-white flex items-center justify-center shadow-lg">
                        <Maximize2 className="w-6 h-6 text-white" />
                      </div>
                      <span className="font-mono text-xs font-bold uppercase tracking-wider bg-black/80 px-3 py-1 rounded-full border border-blue-400">
                        Click to Expand Fullscreen
                      </span>
                    </div>
                  </div>

                  {/* Physical Buttons Mockup */}
                  <div className="absolute -left-[6px] top-28 w-1 h-12 bg-slate-700 rounded-l" />
                  <div className="absolute -left-[6px] top-44 w-1 h-12 bg-slate-700 rounded-l" />
                  <div className="absolute -right-[6px] top-36 w-1 h-14 bg-slate-700 rounded-r" />
                </div>

                {/* Subtitle tag under phone */}
                <div className="mt-3 text-center">
                  <span className="inline-flex items-center gap-1.5 font-mono text-[11px] text-slate-400">
                    <Eye className="w-3.5 h-3.5 text-blue-400" />
                    <span>Real 1080x2400 Android test screenshot</span>
                  </span>
                </div>
              </div>

            </div>

            {/* Right: Technical Deep-Dive & Quick Switcher */}
            <div className="lg:col-span-7 space-y-6">
              
              {/* Category & Badge */}
              <div className="flex flex-wrap items-center gap-3">
                <span className="px-3 py-1 rounded-md bg-[#1E293B] text-slate-300 font-mono text-xs font-bold uppercase tracking-wider">
                  {activeScreen.categoryLabel}
                </span>

                <span className={`px-3 py-1 rounded-md font-mono text-xs font-bold uppercase tracking-wider border ${activeScreen.badgeColor}`}>
                  {activeScreen.badge}
                </span>

                <span className="ml-auto text-xs font-mono text-slate-500">
                  {activeScreenIndex + 1} / {APP_SCREENS.length}
                </span>
              </div>

              {/* Title & Subtitle */}
              <div>
                <h3 className="text-2xl sm:text-4xl font-heading font-black text-white">
                  {activeScreen.title}
                </h3>
                <p className="text-sm sm:text-base font-mono text-blue-400 mt-1 font-semibold">
                  {activeScreen.subtitle}
                </p>
              </div>

              {/* Summary */}
              <p className="text-slate-300 text-sm sm:text-base leading-relaxed">
                {activeScreen.summary}
              </p>

              {/* Feature Checklist */}
              <div className="space-y-2.5 pt-2">
                <span className="text-xs font-mono uppercase tracking-widest text-slate-400 font-bold block">
                  Key Defensive Capabilities
                </span>
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
                  {activeScreen.features.map((feat, idx) => (
                    <div key={idx} className="flex items-start gap-2 text-xs text-slate-300 bg-[#0F1626] border border-[#1E293B] rounded-lg p-2.5">
                      <CheckCircle2 className="w-4 h-4 text-emerald-400 flex-shrink-0 mt-0.5" />
                      <span>{feat}</span>
                    </div>
                  ))}
                </div>
              </div>

              {/* Technical Specifications Grid */}
              <div className="pt-2">
                <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 bg-[#080C16] border-2 border-[#1E293B] rounded-xl p-3.5">
                  <div>
                    <span className="text-[10px] font-mono text-slate-500 uppercase block">MITRE Tactic</span>
                    <span className="text-xs font-mono font-bold text-white mt-0.5 block truncate">{activeScreen.techSpecs.mitre}</span>
                  </div>
                  <div>
                    <span className="text-[10px] font-mono text-slate-500 uppercase block">Engine</span>
                    <span className="text-xs font-mono font-bold text-blue-400 mt-0.5 block truncate">{activeScreen.techSpecs.engine}</span>
                  </div>
                  <div>
                    <span className="text-[10px] font-mono text-slate-500 uppercase block">Latency</span>
                    <span className="text-xs font-mono font-bold text-emerald-400 mt-0.5 block truncate">{activeScreen.techSpecs.latency}</span>
                  </div>
                  <div>
                    <span className="text-[10px] font-mono text-slate-500 uppercase block">Protocol</span>
                    <span className="text-xs font-mono font-bold text-amber-400 mt-0.5 block truncate">{activeScreen.techSpecs.protocol}</span>
                  </div>
                </div>
              </div>

              {/* Interactive Screen Switcher Carousel Mini-Row */}
              <div className="pt-4 border-t border-[#1E293B]">
                <div className="flex items-center justify-between mb-3">
                  <span className="text-xs font-mono uppercase tracking-wider text-slate-400 font-semibold">
                    Select Screen To Preview
                  </span>
                  <div className="flex items-center gap-1.5">
                    <button
                      onClick={() => {
                        setActiveScreenIndex((prev) => (prev - 1 + APP_SCREENS.length) % APP_SCREENS.length);
                        sounds.playClick(600, 0.02);
                      }}
                      className="p-1.5 rounded-lg bg-[#0F1626] border border-[#1E293B] hover:border-blue-500 text-slate-300 hover:text-white transition-all"
                      title="Previous Screen"
                    >
                      <ChevronLeft className="w-4 h-4" />
                    </button>
                    <button
                      onClick={() => {
                        setActiveScreenIndex((prev) => (prev + 1) % APP_SCREENS.length);
                        sounds.playClick(600, 0.02);
                      }}
                      className="p-1.5 rounded-lg bg-[#0F1626] border border-[#1E293B] hover:border-blue-500 text-slate-300 hover:text-white transition-all"
                      title="Next Screen"
                    >
                      <ChevronRight className="w-4 h-4" />
                    </button>
                  </div>
                </div>

                <div className="flex items-center gap-2 overflow-x-auto pb-2 scrollbar-thin">
                  {APP_SCREENS.map((screen, idx) => (
                    <button
                      key={screen.id}
                      onClick={() => {
                        setActiveScreenIndex(idx);
                        sounds.playClick(700, 0.02);
                      }}
                      className={`flex-shrink-0 w-16 h-24 rounded-lg overflow-hidden border-2 transition-all relative ${
                        activeScreenIndex === idx
                          ? 'border-blue-500 scale-105 shadow-solid-blue'
                          : 'border-slate-800 opacity-60 hover:opacity-100 hover:border-slate-600'
                      }`}
                    >
                      <img
                        src={asset(`/images/app_screens/${screen.filename}`)}
                        alt={screen.title}
                        className="w-full h-full object-cover object-top"
                      />
                      <div className="absolute inset-x-0 bottom-0 bg-black/80 px-1 py-0.5 text-[8px] font-mono text-center text-white truncate">
                        #{idx + 1}
                      </div>
                    </button>
                  ))}
                </div>
              </div>

            </div>

          </div>
        </div>

        {/* FULL GRID OF ALL SCREENS WITH NEO-BRUTALIST CARDS */}
        <div className="space-y-6">
          <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 border-b-2 border-[#1E293B] pb-4">
            <div>
              <h3 className="text-xl sm:text-2xl font-heading font-black text-white">
                Complete Mobile Telemetry Gallery
              </h3>
              <p className="text-xs font-mono text-slate-400 mt-0.5">
                Click any phone card to open full-resolution inspection modal with zoom
              </p>
            </div>

            <div className="flex items-center gap-2 text-xs font-mono text-slate-400">
              <span className="w-2.5 h-2.5 rounded-full bg-emerald-400 animate-pulse" />
              <span>8 Production Screens Verified</span>
            </div>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
            {filteredScreens.map((screen) => {
              const originalIndex = APP_SCREENS.findIndex(s => s.id === screen.id);
              return (
                <div
                  key={screen.id}
                  onClick={() => openLightbox(originalIndex)}
                  className="group bg-[#0B0F1A] border-2 border-[#1E293B] hover:border-blue-500 rounded-2xl p-4 transition-all duration-300 hover:-translate-y-1 hover:shadow-solid-blue flex flex-col justify-between cursor-pointer"
                >
                  {/* Phone Mockup Container */}
                  <div className="w-full h-72 rounded-xl bg-black border-2 border-slate-800 overflow-hidden relative mb-4 group-hover:border-blue-500/60 transition-colors">
                    <img
                      src={asset(`/images/app_screens/${screen.filename}`)}
                      alt={screen.title}
                      className="w-full h-full object-cover object-top group-hover:scale-105 transition-transform duration-500"
                      loading="lazy"
                    />

                    {/* Top status indicator tag */}
                    <div className="absolute top-2 left-2 right-2 flex items-center justify-between pointer-events-none">
                      <span className="px-2 py-0.5 rounded bg-black/80 backdrop-blur-sm text-[9px] font-mono text-white border border-white/20">
                        {screen.categoryLabel}
                      </span>
                      <span className={`px-2 py-0.5 rounded text-[9px] font-mono font-bold border backdrop-blur-sm ${screen.badgeColor}`}>
                        {screen.badge}
                      </span>
                    </div>

                    {/* Hover expand overlay */}
                    <div className="absolute inset-0 bg-blue-950/70 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center gap-2 text-white">
                      <Maximize2 className="w-5 h-5" />
                      <span className="font-mono text-xs font-bold uppercase tracking-wider">Inspect</span>
                    </div>
                  </div>

                  {/* Card Info */}
                  <div className="space-y-2 flex-1 flex flex-col justify-between">
                    <div>
                      <h4 className="font-heading font-black text-white text-base group-hover:text-blue-400 transition-colors">
                        {screen.title}
                      </h4>
                      <p className="text-xs text-slate-400 mt-1 line-clamp-2">
                        {screen.summary}
                      </p>
                    </div>

                    <div className="pt-3 border-t border-[#1E293B] flex items-center justify-between text-[11px] font-mono text-slate-500">
                      <span>{screen.techSpecs.mitre}</span>
                      <span className="text-blue-400 font-semibold group-hover:underline flex items-center gap-1">
                        View Details <ChevronRight className="w-3 h-3" />
                      </span>
                    </div>
                  </div>

                </div>
              );
            })}
          </div>
        </div>

      </div>

      {/* FULLSCREEN LIGHTBOX MODAL */}
      {lightboxOpen && (
        <div 
          className="fixed inset-0 z-50 bg-black/90 backdrop-blur-md flex items-center justify-center p-4 sm:p-6"
          onClick={() => setLightboxOpen(false)}
        >
          <div 
            className="relative max-w-5xl w-full bg-[#090D1A] border-2 border-blue-500 rounded-3xl p-6 sm:p-8 shadow-2xl overflow-hidden max-h-[92vh] flex flex-col"
            onClick={(e) => e.stopPropagation()}
          >
            {/* Top Bar */}
            <div className="flex items-center justify-between pb-4 border-b-2 border-[#1E293B]">
              <div className="flex items-center gap-3">
                <span className="px-3 py-1 rounded bg-blue-600 text-white font-mono text-xs font-bold">
                  SCREEN #{lightboxIndex + 1}
                </span>
                <span className="font-heading font-black text-white text-lg sm:text-xl">
                  {APP_SCREENS[lightboxIndex].title}
                </span>
                <span className={`hidden sm:inline px-2.5 py-0.5 rounded text-[11px] font-mono font-bold border ${APP_SCREENS[lightboxIndex].badgeColor}`}>
                  {APP_SCREENS[lightboxIndex].badge}
                </span>
              </div>

              <div className="flex items-center gap-2">
                <button
                  onClick={() => {
                    setLightboxIndex((prev) => (prev - 1 + APP_SCREENS.length) % APP_SCREENS.length);
                    sounds.playClick(650, 0.02);
                  }}
                  className="p-2 rounded-xl bg-[#0F1626] border border-[#1E293B] hover:border-blue-500 text-slate-300 hover:text-white transition-colors"
                  title="Previous (Left Arrow)"
                >
                  <ChevronLeft className="w-5 h-5" />
                </button>
                <button
                  onClick={() => {
                    setLightboxIndex((prev) => (prev + 1) % APP_SCREENS.length);
                    sounds.playClick(650, 0.02);
                  }}
                  className="p-2 rounded-xl bg-[#0F1626] border border-[#1E293B] hover:border-blue-500 text-slate-300 hover:text-white transition-colors"
                  title="Next (Right Arrow)"
                >
                  <ChevronRight className="w-5 h-5" />
                </button>
                <button
                  onClick={() => {
                    sounds.playClick(500, 0.02);
                    setLightboxOpen(false);
                  }}
                  className="p-2 rounded-xl bg-red-500/10 border border-red-500/30 text-red-400 hover:bg-red-500 hover:text-white transition-colors ml-2"
                  title="Close (ESC)"
                >
                  <X className="w-5 h-5" />
                </button>
              </div>
            </div>

            {/* Modal Body: Two columns */}
            <div className="grid grid-cols-1 md:grid-cols-12 gap-6 pt-6 overflow-y-auto flex-1 pr-1">
              
              {/* Fullscreen Image Preview */}
              <div className="md:col-span-5 flex justify-center items-center bg-[#04060A] rounded-2xl p-4 border border-[#1E293B]">
                <img
                  src={asset(`/images/app_screens/${APP_SCREENS[lightboxIndex].filename}`)}
                  alt={APP_SCREENS[lightboxIndex].title}
                  className="max-h-[62vh] object-contain rounded-xl shadow-2xl border-2 border-slate-700"
                />
              </div>

              {/* Technical Annotations */}
              <div className="md:col-span-7 space-y-4 flex flex-col justify-between">
                <div className="space-y-4">
                  <div>
                    <span className="text-xs font-mono uppercase tracking-widest text-blue-400 font-bold">
                      {APP_SCREENS[lightboxIndex].subtitle}
                    </span>
                    <p className="text-slate-300 text-sm leading-relaxed mt-1">
                      {APP_SCREENS[lightboxIndex].summary}
                    </p>
                  </div>

                  <div className="space-y-2">
                    <span className="text-xs font-mono uppercase tracking-widest text-slate-400 font-bold block">
                      Architectural Capabilities
                    </span>
                    <div className="space-y-2">
                      {APP_SCREENS[lightboxIndex].features.map((feat, i) => (
                        <div key={i} className="flex items-start gap-2 text-xs text-slate-300 bg-[#0F1626] border border-[#1E293B] rounded-lg p-2.5">
                          <CheckCircle2 className="w-4 h-4 text-emerald-400 flex-shrink-0 mt-0.5" />
                          <span>{feat}</span>
                        </div>
                      ))}
                    </div>
                  </div>

                  {/* Tech specs table */}
                  <div className="grid grid-cols-2 gap-3 bg-[#080C16] border border-[#1E293B] rounded-xl p-3 text-xs font-mono">
                    <div>
                      <span className="text-[10px] text-slate-500 uppercase block">MITRE Reference</span>
                      <span className="font-bold text-white">{APP_SCREENS[lightboxIndex].techSpecs.mitre}</span>
                    </div>
                    <div>
                      <span className="text-[10px] text-slate-500 uppercase block">Inference Engine</span>
                      <span className="font-bold text-blue-400">{APP_SCREENS[lightboxIndex].techSpecs.engine}</span>
                    </div>
                    <div>
                      <span className="text-[10px] text-slate-500 uppercase block">Reaction Latency</span>
                      <span className="font-bold text-emerald-400">{APP_SCREENS[lightboxIndex].techSpecs.latency}</span>
                    </div>
                    <div>
                      <span className="text-[10px] text-slate-500 uppercase block">Protocol Defense</span>
                      <span className="font-bold text-amber-400">{APP_SCREENS[lightboxIndex].techSpecs.protocol}</span>
                    </div>
                  </div>
                </div>

                {/* Footer hint */}
                <div className="pt-4 border-t border-[#1E293B] flex items-center justify-between text-xs font-mono text-slate-500">
                  <span>Use Left/Right arrows to flip screens</span>
                  <span>ESC to exit modal</span>
                </div>
              </div>

            </div>

          </div>
        </div>
      )}

    </section>
  );
};
