# PowerLiq 0.1.1
Experimental Liquid Glass skin for Poweramp v3 build 1025. Uses the official [Poweramp skin SDK reference](https://github.com/maxmpz/powerampapi/tree/29b5a63de922d7b4adac01a78585fb8e733e5a5d), build 1007, without introducing post-1025 resource IDs. The glass look is an approximation using gradients, transparency and outlines, not real-time refraction. Poweramp's own album-art background controls remain available. No music permissions or networking in the skin app.

Builds run on GitHub Actions; successful APKs are attached to prereleases. Install the APK, then Poweramp → Settings → Look and Feel → Skin → PowerLiq. Device compatibility is not yet verified.

Signing: first previews use a disposable debug certificate unless the repository owner supplies a private JKS key (alias powerliq, identical store and key passwords) through Actions secrets POWERLIQ_KEYSTORE_BASE64 and POWERLIQ_STORE_PASSWORD. Do not commit any signing key. Without a stable certificate, Android can require uninstalling the previous skin before updating; Poweramp itself is unaffected.

## 0.1.1
Use the SDK's native plain seekbar overlay, selected after the alternative layout option, rather than the static waveform overlay. The setting is on by default for new installs. Device testing of this correction is pending.

## 0.2.0
Reference-inspired layout: compact waveform near artwork, independent transport row, understated neutral glass, transparent navigation option, alternate linear seekbar. Experimental scene overrides; verify layout on device before treating as final. On upgrade select the new reference layout and no-background option explicitly if old settings were retained. No true refraction.

## 0.3.0
Native granular editor, independent controls across seven pages. Reference-only geometry options retain the 0.2 layout. Glass is gradient-based. Resource IDs emitted with the build for future pinning. Device verification required; overlapping controls are possible at extreme sizes. The settings architecture is independently implemented using the official SDK; no assets or code from other commercial skins are included.

## 0.4.0
Single dark reference layout; obsolete layout overlays and conflicting white fill/black icon choices removed. Grouped native settings with page icons and option swatches; preview icons are static, not a live player. Align play/pause geometry and keep transport visible during seeking; device animation verification pending. Permanent signing requires Actions secret POWERLIQ_SIGNING in password:base64-keystore format (or existing two-secret setup). Unsigned-key builds are test artifacts only. Resource IDs are attached to signed releases and restored in subsequent builds. A one-time reinstall is needed to switch from ephemeral signing.

## 0.5.0
Three coordinated presets with independent overrides, two-layer optical highlights, native animation-state restoration and optional three-button transport. The companion Studio uses a JSON model generated from the same skin styles/options. Studio previews demo content only; Android application sandbox and the documented SDK do not expose a supported write path into Poweramp's private skin settings. Copy the chosen values and apply them in Poweramp manually. Stable IDs are restored from a prior release or artifact where available. Signing secret is still required for a permanent release. Device validation remains required.

## 0.6.0
Native-only settings reorganized using the eight-section structure of the inspected Proxima APK as a reference. Original resources and SDK assets only; no Proxima code, drawables, or licensing logic copied. Independent controls for accent, background, artwork, buttons, waveform, navigation, lyrics and limited equalizer cosmetics. Studio removed from the launcher. Device validation is still required; not full Proxima parity.

## 0.7.0
Expanded native settings based on analysis of the reference skin menu, not copied code or assets. Original palette of 68 accent pairs and 16 backgrounds, Material You colors on Android 12+, individual corner geometry for buttons and category backgrounds, selected track state styling, granular artwork settings, native seekbar variants, lyrics and mini-player options, and equalizer cosmetics. Some settings are approximate to the native SDK and need device verification; plain seekbar uses native scene geometry. No detached editor, no exact Proxima clone. Remaining parity gaps: original fonts, specialized layouts and visualizer presets, dedicated player gradient/transparent background modes, volume slider and sleep timer options. Permanent signing requires existing secret.

## 0.8.0
All eight reference menu areas covered using native Poweramp styles. Original background gradients, two layouts, 32 font families (21 OFL downloads and 11 Android fonts), 33 lyrics fonts, six artwork motion configurations, six seekbar configurations, DSP master volume slider, sleep timer, navigation variants, parametric EQ and 12 bar spectrum configurations. Not a pixel-identical clone; custom modes use available native SDK behavior. Actual rendering and all controls require device testing. No new release published without compilation. Permanent signing requires a configured secret.

## 0.8.1
Screenshot regression fix: dark native background defaults and disabled PinLight; only checked tracks get the custom selection drawable; explicit square transport bounds and stable playing state; more visible navigation; artwork and buttons reset to larger defaults. Affected option keys reset intentionally; other settings retained. Checked-list styling and exact player rendering need device testing.

## 0.9.0
Rebuilt native settings by element and effect. Opaque solid dark default; documented MilkView multipliers and zero lighten; native adaptive modes. Build-1003 editable utility button styles, fixed/static waveform behavior, and custom geometry for native linear seekbars. Checked track style only applies to checked items. Solid/gradient/wallpaper modes hide MilkView and can affect fullscreen visualization; album modes retain MilkView. Device validation remains required. Signing still requires configured secret.
