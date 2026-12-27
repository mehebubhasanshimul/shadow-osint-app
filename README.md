# SHADOW OSINT APP v2.2.0
Default Render backend (https://shadow-osint-app-backend.onrender.com, editable in Settings) with direct-scan fallback. No login, no API key. In-app update check via GitHub Releases. Public-data OSINT checks in parallel: phone, email, username, IP, domain, URL, hash (MD5/SHA1/SHA256), password range (k-anonymity).
Android-style UI: bottom navigation (Scan/Tools/History/Settings), FAB, pull-to-refresh, haptics, adaptive cyberpunk eye icon, splash screen.
Tools: IP converter, CIDR calculator, DNS lookup, port reference, CVE search (NVD), MAC vendor, hash generator, password strength.
Web: open `index.html`. Android: WebView wrapper in `android/`.
Developer: **MEHEBUB HASAN SHIMUL** · CYBER TEAM HELP
Authorized use only. No Truecaller login/unofficial lookup — TruecallerJS needs account login/token, so it is intentionally not integrated.

v2.2.0: WhatsApp/Telegram phone cards are Fallback/Manual with "No Public API" status (wa.me/t.me manual open only, privacy-settings note). No MTProto login, api_id/api_hash, session, contact import/resolve or profile-photo download. Native Android shell: splash, native bottom navigation, radar scan loading animation, skeleton cards, offline assets.

v2.2.0: Big result boxes — large summary hero card (avatar/icon, detected type, data score, key findings, stats) and larger readable result cards with expandable raw JSON, copy/export.
