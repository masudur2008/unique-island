# Release signing

Android refuses to install an APK over another one unless both are signed with the same certificate.
The release key therefore has to outlive the whole app: if it is lost, no existing user can update and
only a **new application ID** fixes the situation.

The key is **never** committed to this repository.

## 1. Create the key (once)

```bash
keytool -genkeypair -v \
  -keystore unique-island.p12 \
  -storetype PKCS12 \
  -alias uniqueisland \
  -keyalg RSA -keysize 4096 -validity 10000
```

- `-alias uniqueisland` must match the alias used in `.github/workflows/android.yml`.
- Pick a long password and store it in a password manager.

## 2. Back it up — three copies

1. Password manager (file + password)
2. Offline copy on a USB stick or external drive
3. Encrypted copy in the cloud

The `.p12` file and its password are both required. Neither can be recovered.

## 3. Certificate fingerprint

```bash
keytool -list -v -keystore unique-island.p12 -storetype PKCS12 -alias uniqueisland \
  | grep 'SHA256:'
```

Take the hex value, remove the colons, lowercase it. Example:

```text
SHA256: 3f:1a:...:9c   →   3f1a...9c
```

## 4. GitHub settings

| Kind | Name | Value |
|---|---|---|
| Secret | `KEYSTORE_BASE64` | `base64 -w0 unique-island.p12` |
| Secret | `KEYSTORE_PASSWORD` | the keystore password |
| Variable | `SIGNING_CERT_SHA256` | the fingerprint from step 3 |

The workflow checks the fingerprint twice: once against the keystore and once against the finished
APK. A mismatch stops the build on purpose, so a wrong key can never be shipped as an update.

## 5. Changing the key

A new key means every user has to uninstall once. The package name stays the same, but Android sees a
different signer:

1. Create the new key and update both secrets and the `SIGNING_CERT_SHA256` variable.
2. Bump `versionName` so a new release is published.
3. Tell users: uninstall the old version, install the new one, then grant Accessibility and
   notification access again.

After that, updates install over the top as usual.
