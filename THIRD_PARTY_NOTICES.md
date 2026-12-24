# Third-party notices

Wiiwicket includes or builds on third-party code and assets. Their copyright
notices and licences remain in effect; the Wiiwicket personal-use licence does
not relicense them.

## Upstream project and renderer

- **Mii Creator / Mii data-format code** — upstream Mii Creator source and
  contributors. The original project terms and notices remain applicable.
- **FFL.js** — Arian K. and the FFL.js contributors. The local copy is in
  `mii-creator-temp/src/external/ffl.js/`; its source comments and README are
  retained. FFLResHigh.dat and the WASM module are packaged for offline use.
- **Three.js** — Copyright © 2010-2024 three.js authors. MIT License; the full
  notice is in `licenses/Three.js-LICENSE`.
- **QR scanner/decoder** — vendored qr-scanner/decoder code and its upstream
  contributors. The copied minified files do not contain a separate licence
  header; retain the upstream project notice and terms when redistributing.

## Bundled JavaScript dependencies

The following notices are included in `licenses/`:

- **three** — MIT License.
- **@datkat21/html** — MIT License, Copyright (c) 2024 datkat21 et al.
- **buffer** — MIT License, Copyright (c) Feross Aboukhadijeh and contributors.
- **localforage** — Apache License 2.0.

Other build-time dependencies retain the licence metadata in their npm package
manifests. Sentry is disabled in Wiiwicket configuration.

## Optional online lookup service

The optional NNID/PNID lookup restores the original project's third-party
archive integration at `https://mii-unsecure.ariankordi.net`. It is not an
official Nintendo service and is not bundled in the APK. Internet access,
the service's availability, and its terms and privacy practices apply when
that feature is used. Online QR image URLs are fetched only from the URL you
enter. Browser-based downloads remain subject to the destination site's CORS
policy; Android includes a native download fallback for those hosts.

## Nintendo and Mii assets

Wiiwicket is not affiliated with Nintendo. Nintendo names, marks, Mii data,
models, and other assets remain the property of their respective owners. No
ownership or additional licence to those assets is granted by the Wiiwicket
licence.
