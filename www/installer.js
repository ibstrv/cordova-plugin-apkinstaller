var exec = require('cordova/exec');

function normalizePath(p) {
  if (!p) return p;
  // handle __cdvfile_ and file:// URLs
  // If developer passes fileEntry.toURL() or nativeURL, strip the scheme
  return p.replace(/^file:\/+/, '').replace(/^https?:\/\/localhost\/__cdvfile_/, '');
}

/**
 * Install an APK from a local path.
 * Accepts: absolute path (/storage/emulated/0/...apk) or file:/// URL.
 */
exports.install = function (path, success, error) {
  try {
    var cleaned = normalizePath(path);
    exec(success, error, 'ApkInstaller', 'install', [cleaned]);
  } catch (e) {
    if (typeof error === 'function') error(String(e));
  }
};

/**
 * Returns true/false via callback: can the app request package installs (unknown sources)?
 */
exports.canRequestPackageInstalls = function (success, error) {
  exec(success, error, 'ApkInstaller', 'canRequestPackageInstalls', []);
};

/**
 * Opens the system Settings screen to allow "Install unknown apps" for this app.
 */
exports.openUnknownSourcesSettings = function (success, error) {
  exec(success, error, 'ApkInstaller', 'openUnknownSourcesSettings', []);
};
