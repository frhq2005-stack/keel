# Android limits (read before enforcement work)

## Truth to keep in mind
No normal app is unbypassable. Safe mode, adb, factory reset, a second phone all exist.
Goal: make bypassing slow and deliberate. Never claim more in the UI.

## App blocking: primary path
UsageStatsManager (Usage access) detects the foreground app; an overlay window
(SYSTEM_ALERT_WINDOW) or blocking activity covers it; a foreground service keeps watch.
Do not rely on Accessibility for the core. Reasons:
- Android 17 Advanced Protection Mode revokes accessibility from apps that are not
  accessibility tools. Never set `isAccessibilityTool=true`; it would be false.
  https://thehackernews.com/2026/03/android-17-blocks-non-accessibility.html
- Google Play restricts its use and needs disclosure and review.
Accessibility is an OPTIONAL add-on (browser URL blocking, short-video feeds), with a
clear disclosure screen. The app must stay useful without it.

## Permissions onboarding
One screen per permission: why, what we never read, button, live "granted" check.
Sideloaded APKs on Android 13+ may show accessibility and similar as restricted:
guide the user to App info > menu > Allow restricted settings.
Ask for battery optimisation exemption; document OEM killers (Xiaomi, Samsung, etc.).

## Adult content filter
VpnService, local only: capture DNS, block by list, forward the rest to a family resolver
(Cloudflare for Families 1.1.1.3 / 1.0.0.3; verify in their docs).
Limits to show the user:
- Only one VPN can be active; another VPN replaces the filter.
- Apps using their own encrypted DNS can slip past; block known DoH endpoints.
- DNS sees domains, not pages: it cannot filter one post inside a mixed site.
- IPv6 must be handled or it leaks.
Offer "always-on VPN" setup instructions.

## Uninstall protection
Device admin blocks uninstall until deactivated. Device owner (set by adb on a fresh
device) is stronger and is an advanced, documented option only. Opt-in, with exit path.

## Distribution
Personal sideload first. `adb install` is exempt from Android developer verification.
Verification began 30 Sep 2026 in BR, ID, SG, TH and is planned to widen in 2027;
register the developer and package name before giving APKs to others.
https://developer.android.com/blog/posts/android-developer-verification-rolling-out-to-all-developers-on-play-console-and-android-developer-console

## Must test on a real phone (emulator is not proof)
Overlay over other apps, service surviving overnight, reboot restore, VPN, OEM battery
behaviour. List these in your report for the human to check.

## Failure behaviour
If a permission is lost or a service dies: show a loud status card and a notification.
Never silently pretend protection is on.
