# Release signing

Android only installs an update over an existing app if both are signed with the same key.
You create that key once, keep it forever, and give GitHub a copy as a secret.

**Keep the key file and password private, and back both up.** If you lose them, you can't ship
updates to people who already have the app. Never commit the file to the repository.

## 1. Create the key (once, on your own computer)

`keytool` comes with Java. If the command isn't found, it's inside Android Studio's `jbr/bin` folder.

```
keytool -genkeypair -v -keystore slimymusic-release.jks -alias slimymusic -keyalg RSA -keysize 4096 -validity 10000
```

It asks for a password (use a long one from a password manager) and a name. Any name is fine.

## 2. Turn the file into text

- macOS: `base64 -i slimymusic-release.jks | pbcopy`
- Linux: `base64 -w0 slimymusic-release.jks`
- Windows PowerShell: `[Convert]::ToBase64String([IO.File]::ReadAllBytes("$PWD\slimymusic-release.jks")) | Set-Clipboard`

## 3. Add two secrets on GitHub

Repository → Settings → Secrets and variables → Actions → New repository secret.

| Name | Value |
| --- | --- |
| `SIGNING_KEYSTORE_BASE64` | The text from step 2 |
| `SIGNING_PASSWORD` | The password from step 1 |

## 4. Switch your phone over (once)

A copy of the app signed with an older key can't be updated to the new one. Uninstall it, then
install the new APK. Your music files aren't touched; only the theme settings reset.

## What the workflow does

- With the secrets set, release APKs are signed with your key.
- Without them, ordinary builds use a temporary debug key, and tagged releases fail on purpose.
