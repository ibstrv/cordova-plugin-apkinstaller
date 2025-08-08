# cordova-plugin-apkinstaller

Install local APK files on Android 7-15 using `FileProvider` and AndroidX.

## Install

```bash
cordova plugin add cordova-plugin-apkinstaller
```

## Usage

```js
document.addEventListener('deviceready', function () {
  var path = cordova.file.externalDataDirectory + 'myapp.apk';
  cordova.plugins.apkinstaller.install(path, function () {
    console.log('Install intent sent');
  }, function (err) {
    console.error('Install error:', err);
    if (err === 'INSTALL_UNKNOWN_APPS_NOT_ALLOWED') {
      cordova.plugins.apkinstaller.openUnknownSourcesSettings();
    }
  });
});
```

Also available:

```js
cordova.plugins.apkinstaller.canRequestPackageInstalls(function (yes) {
  console.log('Can install unknown sources?', !!yes);
});
```

## Notes

- Uses Cordova's built-in provider authority: `${applicationId}.cdv.core.file.provider`.
- Ships `res/xml/cdv_core_file_provider_paths.xml` with `<external-files-path path="."/>`.
- Requires Android permission: `REQUEST_INSTALL_PACKAGES` (added automatically).
- On Android 8+, user must allow "Install unknown apps" for your app.
