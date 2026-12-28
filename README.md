# SHADOW OSINT APP v2.6.0
Cloud engine (URL hidden in app; Settings shows Backend Connected status only) with direct-scan fallback. No login, no API key. In-app update check via GitHub Releases. Public-data OSINT checks in parallel: phone, email, username, IP, domain, URL, hash (MD5/SHA1/SHA256), password range (k-anonymity).
Android-style UI: bottom navigation (Scan/Tools/History/Settings), FAB, pull-to-refresh, haptics, adaptive cyberpunk eye icon, splash screen.
Tools: IP converter, CIDR calculator, DNS lookup, port reference, CVE search (NVD), MAC vendor, hash generator, password strength.
Web: open `index.html`. Android: WebView wrapper in `android/`.
Developer: **MEHEBUB HASAN SHIMUL** · CYBER TEAM HELP
Authorized use only. No Truecaller login/unofficial lookup — TruecallerJS needs account login/token, so it is intentionally not integrated.

v2.2.0: WhatsApp/Telegram phone cards are Fallback/Manual with "No Public API" status (wa.me/t.me manual open only, privacy-settings note). No MTProto login, api_id/api_hash, session, contact import/resolve or profile-photo download. Native Android shell: splash, native bottom navigation, radar scan loading animation, skeleton cards, offline assets.

v2.2.0: Big result boxes — large summary hero card (avatar/icon, detected type, data score, key findings, stats) and larger readable result cards with expandable raw JSON, copy/export.


v2.5.0: Pro UI (aurora animated background, animated gradient/typing text, fixed coloring bottom navigation, ripple, native splash/status bar, no zoom/scrollbars, back handling), 50s streaming scan with elapsed progress and partial results, Google/Bing/DuckDuckGo search link cards (no scraping), TikTok account details via public oEmbed, Codeforces/Stack Exchange/DuckDuckGo instant answer, digital footprint summary score, 30 open-source OSINT tools catalog + Base64/URL/JWT/UUID/timestamp tools, in-app update download with progress + install prompt.


## Changelog
### v2.6.0
- New user-supplied SHADOW OSINT icon (adaptive/launcher/splash/header) and wallpaper (splash + dimmed home background).
- Full blue cyber UI redesign matching the artwork; scroll fix preserved and swipe-tested.
- New lawful public modules: Lichess, Chess.com, crates.io, Wikipedia user; domain DNS CAA/SOA added.
- Backend scan retry-once + direct fallback reliability; Holehe/account-probe cards remain filtered out of the app.
- Android security/performance: allowBackup off, file/content access off, mixed content blocked, safe browsing on, update download restricted to github.com HTTPS, compressed wallpaper asset.
