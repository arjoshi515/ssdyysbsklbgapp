/**
 * EXAMPLE — merge privacy hosting into an EXISTING Japa Tracker doGet().
 * Do not add a second doGet() to the same project; combine into one function.
 *
 * Copy the privacy branch into your existing Code.gs doGet(e) at the very top.
 */

function doGet(e) {
  var params = (e && e.parameter) ? e.parameter : {};

  // --- Privacy policy (add this block first) ---
  var page = params.page || params.privacy || '';
  if (page === 'privacy' || page === '1' || page === 'true') {
    return HtmlService.createHtmlOutputFromFile('PrivacyPolicy')
      .setTitle('Privacy Policy — GYS APP')
      .setXFrameOptionsMode(HtmlService.XFrameOptionsMode.ALLOWALL)
      .addMetaTag('viewport', 'width=device-width, initial-scale=1');
  }
  // --- End privacy block ---

  // Existing Japa Tracker API GET handlers below (search, getAll, etc.)
  // return handleJapaApiGet_(params);
  throw new Error('Replace this stub with your existing japa API doGet logic.');
}
