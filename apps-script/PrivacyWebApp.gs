/**
 * GYS APP — Privacy Policy web page (HtmlService).
 *
 * Project: https://script.google.com/u/0/home/projects/1EoioZuml6MNvvaBeGU8Ysq7BUDh0QWyoVUTyqAevQvWSMdGeZ2JJoZJy/edit
 *
 * Deploy options:
 * A) Same project as Japa Tracker API — add the privacy branch at the top of your existing doGet().
 * B) Standalone — use doGet() below as the only doGet in the project (separate deployment).
 *
 * Public URL (after deploy):
 *   https://script.google.com/macros/s/DEPLOYMENT_ID/exec?page=privacy
 */

/** Serves PrivacyPolicy.html for Play Console and in-app links. */
function servePrivacyPolicy_() {
  return HtmlService.createHtmlOutputFromFile('PrivacyPolicy')
    .setTitle('Privacy Policy — GYS APP')
    .setXFrameOptionsMode(HtmlService.XFrameOptionsMode.ALLOWALL)
    .addMetaTag('viewport', 'width=device-width, initial-scale=1');
}

/**
 * Standalone doGet — use ONLY if this project has no other doGet (e.g. japa API).
 * Otherwise merge the privacy branch into your existing doGet (see README).
 */
function doGet(e) {
  var page = e && e.parameter ? (e.parameter.page || e.parameter.privacy || '') : '';
  if (page === 'privacy' || page === '1' || page === 'true') {
    return servePrivacyPolicy_();
  }
  // Default: show privacy policy (friendly URL without query param).
  return servePrivacyPolicy_();
}

/**
 * Test deployment URL without publishing:
 * Deploy → Test deployments → Install → open the test URL in a browser.
 */
