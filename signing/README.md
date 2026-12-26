# Release signing material

Do not commit private signing material to this public repository.

The release key that was previously committed here (`release.keystore.b64` and
`signing.properties`) was created by an automated workflow and stored in public
Git history. It must be treated as compromised. The files were removed from the
working tree after the 0.11.0 release, but they remain in Git history on purpose
until the owner chooses a history rewrite.

`release.yml` now signs release APKs/AABs only with these GitHub Actions
secrets:

- `RELEASE_KEYSTORE_BASE64`
- `RELEASE_STORE_PASSWORD`
- `RELEASE_KEY_ALIAS`
- `RELEASE_KEY_PASSWORD`

Without all four secrets it builds only the debug APK and does not publish a
GitHub Release. See [SIGNING_ROTATION.md](../docs/release/SIGNING_ROTATION.md)
for the exposure assessment, signing continuity options and phone setup guide.
