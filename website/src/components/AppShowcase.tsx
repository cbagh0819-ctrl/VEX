import React, { useState, useEffect } from 'react';
import { asset } from '../utils/assets';
import { sounds } from '../utils/audio';
import { 
  Smartphone, 
  Maximize2, 
  X, 
  ChevronLeft, 
  ChevronRight, 
  CheckCircle2, 
  Eye 
} from 'lucide-react';

interface AppScreen {
  id: string;
  title: string;
  subtitle: string;
  category: 'core' | 'browser' | 'vcs' | 'soc';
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
    id: 'live_home',
    title: 'VEX Sentinel Core & Risk Radar',
    subtitle: 'Live Device Health Hub & Quick Clean Scan Control',
    category: 'core',
    categoryLabel: 'Sentinel Core',
    filename: 'vex_live_home.png',
    badge: 'DEVICE RISK: SAFE',
    badgeColor: 'bg-emerald-500/20 text-emerald-400 border-emerald-500/40',
    summary: 'Primary command interface running on physical Android hardware (com.vex.security). Combines real-time system health telemetry with instant one-tap security scanners.',
    features: [
      'Real-time Device Risk indicator with Sentinel mascot guard ("Everything is good • No threats detected")',
      'One-tap ⚡ QUICK CLEAN SCAN across installed third-party APKs and recent device storage',
      'Direct launcher cards for APK Check, QR Photos Check, Photo Scan, Video Scan, Wi-Fi Check & USB/OTG',
      'Unified bottom navigation dock: Home, VB (VEX Browser), VCS (Call Shield), Dashboard & Settings'
    ],
    techSpecs: {
      mitre: 'T1636 / T1437',
      engine: 'Kotlin Compose + ThreatEngine',
      latency: '< 15 ms UI',
      protocol: 'On-Device + FastAPI Sync'
    }
  },
  {
    id: 'live_modules',
    title: '12-Vector Security Matrix & Locker',
    subtitle: 'Complete Endpoint Defense Grid & Privacy Vault',
    category: 'core',
    categoryLabel: 'Sentinel Core',
    filename: 'vex_live_modules.png',
    badge: '12 DEFENSE MODULES',
    badgeColor: 'bg-rose-500/20 text-rose-400 border-rose-500/40',
    summary: 'Full scrollable suite of VEX specialized cyber defense utilities protecting against network attacks, forensic metadata leaks, malicious links, telecom floods, and unauthorized media access.',
    features: [
      'Wi-Fi Check & USB / OTG Check to inspect rogue APs and external storage payloads',
      'No Metadata & File Deep Scan modules for forensic EXIF verification and malware checks',
      'URL Check & Bomb Shield for phishing detection and SMS/call flood prevention',
      'VEX Browser, VEX Locker encrypted vault ("Hide photos, videos & files"), and Recent Activity feed'
    ],
    techSpecs: {
      mitre: 'T1204 / T1091',
      engine: 'Room DB + WorkManager',
      latency: '< 20 ms Trigger',
      protocol: 'Android SAF + Local Encryption'
    }
  },
  {
    id: 'live_browser',
    title: 'VEX Incognito Browser & AdGuard DNS',
    subtitle: 'Hardened Web Sandbox with Live DNS & Tracker Filtering',
    category: 'browser',
    categoryLabel: 'VEX Browser',
    filename: 'vex_live_browser.png',
    badge: 'SHIELD ACTIVE • ADGUARD DNS',
    badgeColor: 'bg-cyan-500/20 text-cyan-400 border-cyan-500/40',
    summary: 'Custom incognito browser built directly into VEX with zero login tracking, real-time AdGuard DNS resolution, permission blocking, and an isolated Downloads Vault.',
    features: [
      'Live DNS shield status pill routing queries via dns.adguard.com with blocked request counter',
      'Real-time telemetry chips monitoring ADS, THREATS, PERMS, and TURBO mode',
      'Integrated anti-redirect protection and encrypted private Downloads Vault',
      'Instant one-tap session wipe (trash icon) eliminating cookies and browsing traces'
    ],
    techSpecs: {
      mitre: 'T1512 / T1437',
      engine: 'VexBrowserEngine + AdGuard DoH',
      latency: 'AdGuard Filtered',
      protocol: 'DNS-over-HTTPS + Zero Cache'
    }
  },
  {
    id: 'live_browser_launcher',
    title: 'Quick Secure Sandbox Launcher',
    subtitle: 'Zero-Tracking Safe Portal & Privacy Search Dock',
    category: 'browser',
    categoryLabel: 'VEX Browser',
    filename: 'vex_live_browser_launcher.png',
    badge: 'ZERO TRACKING',
    badgeColor: 'bg-teal-500/20 text-teal-400 border-teal-500/40',
    summary: 'Sanitized quick-launch portal inside VEX Browser allowing rapid access to trusted privacy search and reference platforms behind active anti-tracker enforcement.',
    features: [
      'One-tap verified shortcuts for DuckDuckGo, Google, Wikipedia, and GitHub',
      'Enforces permission quarantine to stop silent camera, mic, or sensor harvesting',
      'Pre-inspects outgoing URLs against phishing heuristics before page navigation',
      'Protected navigation bar with instant home reset, history controls, and SSL lock indicator'
    ],
    techSpecs: {
      mitre: 'T1071 / T1437',
      engine: 'Hardened WebClient Filter',
      latency: '< 10 ms Check',
      protocol: 'TLS 1.3 + Anti-Fingerprint'
    }
  },
  {
    id: 'live_vcs',
    title: 'VCS Spam Call & SMS Blocker',
    subtitle: 'Truecaller-Equivalent Offline Android Telecom Defense',
    category: 'vcs',
    categoryLabel: 'VCS Call Shield',
    filename: 'vex_live_vcs.png',
    badge: 'CALL SCREENING ACTIVE',
    badgeColor: 'bg-emerald-500/20 text-emerald-400 border-emerald-500/40',
    summary: 'Dedicated VEX Call Screening (VCS) tab integrating directly with the Android Telecom subsystem via VexCallScreeningService to silently drop spam and scam calls before ringing.',
    features: [
      'System-level Android Telecom integration routing incoming calls through VexCallScreeningService',
      '100% offline & private architecture (Truecaller equivalent without uploading personal contacts)',
      'Live counter cards tracking SMS Blocked, Calls intercepted, and total threats Neutralized',
      'Instant master toggle running in System Active • ULTRA VERSION protection mode'
    ],
    techSpecs: {
      mitre: 'T1582 / SMS & Voice Fraud',
      engine: 'VexCallScreeningService + BombShield',
      latency: 'Pre-Ring Drop',
      protocol: 'Android TelecomManager API'
    }
  },
  {
    id: 'live_vcs_tiers',
    title: 'VCS 3-Tier Adaptive Protection Matrix',
    subtitle: 'Configurable Basic, Medium & Ultra Telecom Filtering Rules',
    category: 'vcs',
    categoryLabel: 'VCS Call Shield',
    filename: 'vex_live_vcs_tiers.png',
    badge: '3 PROTECTION TIERS',
    badgeColor: 'bg-amber-500/20 text-amber-400 border-amber-500/40',
    summary: 'Granular 3-tier selector allowing users to scale defense strictness from baseline blacklist filtering to aggressive OTP flood, VoIP spoof, and international call mitigation.',
    features: [
      'BASIC VERSION: Spam blacklists, SMS keyword traps, muted alerts & 60s burst rate limiting (5 SMS / 3 Calls)',
      'MEDIUM VERSION: OTP & password flood interception + spoofed Caller ID & VoIP pattern blocking',
      'Unknown international number filtering paired with silent ringer suppression',
      'ULTRA VERSION: Full automated anomaly lockdown against coordinated SMS/call bombing attacks'
    ],
    techSpecs: {
      mitre: 'T1476 / Telecom Flooding',
      engine: 'SmsBombReceiver + CallBombReceiver',
      latency: '< 5 ms Rule Match',
      protocol: 'Heuristic Burst Window'
    }
  },
  {
    id: 'live_url_phishing',
    title: 'URL Check & Phishing Analyzer',
    subtitle: 'Real-Time Risk Scoring & Typosquatting Detection',
    category: 'core',
    categoryLabel: 'Sentinel Core',
    filename: 'vex_live_url_phishing.png',
    badge: '85 / 100 CRITICAL',
    badgeColor: 'bg-red-500/20 text-red-400 border-red-500/40',
    summary: 'Interactive malicious URL scanner analyzing IP hosts, suspicious TLDs, brand typosquatting, and URL shorteners — caught flagging a PayPal phishing sample at 85/100 CRITICAL.',
    features: [
      'Detects brand impersonation, high-risk TLDs (.xyz), and deceptive credential paths (/login)',
      'Outputs clear numerical RISK SCORE (85 / 100) and escalated RISK LEVEL (CRITICAL)',
      'Built-in Quick Test Samples (Phishing, Malware, Safe) for live security demonstration',
      'Synchronizes threat verdict to the local SOC event database for real-time telemetry'
    ],
    techSpecs: {
      mitre: 'T1204.001 (Malicious Link)',
      engine: 'UrlAnalyzer + ThreatEngine',
      latency: '< 8 ms Heuristic',
      protocol: 'Lexical & Homoglyph Inspect'
    }
  },
  {
    id: 'live_apk_check',
    title: 'APK & App Trojan Inspector',
    subtitle: 'Static Permission Audit & Overlay Malware Detection',
    category: 'core',
    categoryLabel: 'Sentinel Core',
    filename: 'vex_live_apk_check.png',
    badge: 'APK DEEP SCANNER',
    badgeColor: 'bg-blue-500/20 text-blue-400 border-blue-500/40',
    summary: 'Static and behavioral inspector allowing users to audit arbitrary APK installer files from storage or scan all installed third-party apps for dangerous permissions.',
    features: [
      'Dual inspection workflow: APK FILE SCAN (pre-install package check) & INSTALLED APPS',
      'Flags high-risk permission combinations such as SYSTEM_ALERT_WINDOW overlay abuse',
      'Identifies accessibility service hijacking, SMS harvesting, and hidden background receivers',
      'Supports direct file picker selection ("CHOOSE APK FROM STORAGE") for offline verification'
    ],
    techSpecs: {
      mitre: 'T1406 / T1636',
      engine: 'ApkAnalyzer + Drebin Feature Map',
      latency: '< 150 ms Parse',
      protocol: 'PackageManager + Manifest AST'
    }
  },
  {
    id: 'live_soc_dashboard',
    title: 'SOC Operations Dashboard',
    subtitle: 'Live Device Telemetry & Threat Quarantine Metrics',
    category: 'soc',
    categoryLabel: 'SOC & Settings',
    filename: 'vex_live_soc_dashboard.png',
    badge: 'LIVE TELEMETRY: 289 EVENTS',
    badgeColor: 'bg-indigo-500/20 text-indigo-400 border-indigo-500/40',
    summary: 'On-device Security Operations Center aggregating live threat telemetry from every module — showing 289 total events analyzed, 9 quarantined items, 221 safe validations, and 1 active protected endpoint.',
    features: [
      'Real-time counter cards for Total Threats (289), Quarantine (9), Block, Warn & Safe (221)',
      'Tracks Blocked Actions (9), Files Scanned, and URL Threats in a unified dark-plum KPI grid',
      'Monitors Protected Devices count for active mobile endpoints streaming SOC telemetry',
      'Auto-polls backend and local Room ThreatDatabase every 3 seconds for instant visibility'
    ],
    techSpecs: {
      mitre: 'MITRE ATT&CK v14',
      engine: 'SocRepository + Room Telemetry',
      latency: '3s Live Refresh',
      protocol: 'FastAPI /events & /soc/summary'
    }
  },
  {
    id: 'live_settings',
    title: 'Protection & USB / OTG Security',
    subtitle: 'Autonomous Background Monitoring & MTP Guard Policies',
    category: 'soc',
    categoryLabel: 'SOC & Settings',
    filename: 'vex_live_settings.png',
    badge: 'AUTONOMOUS GUARD ON',
    badgeColor: 'bg-purple-500/20 text-purple-400 border-purple-500/40',
    summary: 'Policy control panel managing automated hourly background sweeps, real-time APK install manifest inspection, and hardware-level USB/MTP file transfer protection.',
    features: [
      'Automatic Scanning & configurable 1-Hour periodic background sweep scheduling',
      'APK Deep Scanning toggle inspecting permissions and manifests automatically upon app install',
      'USB / OTG SECURITY suite monitoring files transferred over external MTP / USB connections',
      'Real-time Scan Status ("Active & Monitoring") paired with External Storage Access controls'
    ],
    techSpecs: {
      mitre: 'T1091 (Removable Media)',
      engine: 'FileMonitor + UsbSecurityManager',
      latency: 'Always-On Daemon',
      protocol: 'WorkManager + BroadcastReceiver'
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
            <span>LIVE PHYSICAL DEVICE CAPTURES</span>
          </div>

          <h2 className="text-3xl sm:text-5xl font-heading font-black text-white tracking-tight">
            Inside The <span className="text-transparent bg-clip-text bg-gradient-to-r from-blue-400 via-indigo-300 to-emerald-400">VEX Mobile Suite</span>
          </h2>

          <p className="max-w-2xl text-slate-300 text-sm sm:text-base leading-relaxed">
            Captured directly from the live Android application running on hardware (<code className="text-blue-300 font-mono text-xs">com.vex.security</code>). 
            Inspect the current Sentinel Core UI, AdGuard DNS Incognito Browser, VCS Call Screening, URL &amp; APK analyzers, and live SOC Telemetry Dashboard.
          </p>

          {/* Category Tabs */}
          <div className="flex flex-wrap items-center justify-center gap-2 pt-4">
            {[
              { id: 'all', label: 'All Screens (10)' },
              { id: 'core', label: 'Sentinel Core & Scanners (4)' },
              { id: 'browser', label: 'VEX Browser (2)' },
              { id: 'vcs', label: 'VCS Call & SMS Shield (2)' },
              { id: 'soc', label: 'SOC & Settings (2)' },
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
              
              {/* Smartphone Frame matched to 720x1640 live capture */}
              <div className="relative group cursor-pointer" onClick={() => openLightbox(activeScreenIndex)}>
                {/* Outer Chassis */}
                <div className="w-[272px] sm:w-[296px] h-[615px] sm:h-[668px] rounded-[40px] bg-[#0A0E1A] p-2.5 border-4 border-slate-700 shadow-2xl relative transition-all duration-300 group-hover:border-blue-500 group-hover:shadow-[0_0_35px_rgba(59,130,246,0.3)]">
                  
                  {/* Top bezel speaker grill */}
                  <div className="absolute top-1 left-1/2 -translate-x-1/2 w-12 h-1 bg-slate-800 rounded-full z-30" />

                  {/* Screen Bezel & Display */}
                  <div className="w-full h-full rounded-[30px] overflow-hidden bg-black relative border border-slate-800 flex items-center justify-center">
                    <img
                      src={asset(`/images/app_screens/${activeScreen.filename}`)}
                      alt={activeScreen.title}
                      className="w-full h-full object-contain bg-[#06080D] transition-transform duration-500 group-hover:scale-[1.02]"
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
                    <span>Live capture from connected Android phone</span>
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
                      className={`flex-shrink-0 w-16 h-28 rounded-lg overflow-hidden border-2 transition-all relative bg-black ${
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
                Complete Live Device Screenshot Gallery
              </h3>
              <p className="text-xs font-mono text-slate-400 mt-0.5">
                Click any card to open the full-resolution inspection modal
              </p>
            </div>

            <div className="flex items-center gap-2 text-xs font-mono text-slate-400">
              <span className="w-2.5 h-2.5 rounded-full bg-emerald-400 animate-pulse" />
              <span>10 Live App Screens Captured</span>
            </div>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-5">
            {filteredScreens.map((screen) => {
              const originalIndex = APP_SCREENS.findIndex(s => s.id === screen.id);
              return (
                <div
                  key={screen.id}
                  onClick={() => openLightbox(originalIndex)}
                  className="group bg-[#0B0F1A] border-2 border-[#1E293B] hover:border-blue-500 rounded-2xl p-3.5 transition-all duration-300 hover:-translate-y-1 hover:shadow-solid-blue flex flex-col justify-between cursor-pointer"
                >
                  {/* Phone Mockup Container */}
                  <div className="w-full h-72 rounded-xl bg-black border-2 border-slate-800 overflow-hidden relative mb-3.5 group-hover:border-blue-500/60 transition-colors flex items-center justify-center">
                    <img
                      src={asset(`/images/app_screens/${screen.filename}`)}
                      alt={screen.title}
                      className="w-full h-full object-contain bg-[#06080D] group-hover:scale-105 transition-transform duration-500"
                      loading="lazy"
                    />

                    {/* Bottom-top subtle badge overlay */}
                    <div className="absolute top-2 left-2 right-2 flex items-center justify-between gap-1 pointer-events-none">
                      <span className="px-1.5 py-0.5 rounded bg-black/85 backdrop-blur-sm text-[8px] font-mono text-white border border-white/20 truncate">
                        {screen.categoryLabel}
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
                      <span className={`inline-block px-2 py-0.5 rounded text-[9px] font-mono font-bold border mb-1.5 ${screen.badgeColor}`}>
                        {screen.badge}
                      </span>
                      <h4 className="font-heading font-black text-white text-sm group-hover:text-blue-400 transition-colors leading-snug">
                        {screen.title}
                      </h4>
                      <p className="text-xs text-slate-400 mt-1 line-clamp-2">
                        {screen.summary}
                      </p>
                    </div>

                    <div className="pt-2.5 border-t border-[#1E293B] flex items-center justify-between text-[10px] font-mono text-slate-500">
                      <span className="truncate mr-1">{screen.techSpecs.mitre}</span>
                      <span className="text-blue-400 font-semibold group-hover:underline flex items-center gap-0.5 flex-shrink-0">
                        Inspect <ChevronRight className="w-3 h-3" />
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
