// CloudFront Function (viewer request) on the S3 (default) behaviour.
// React Router pages like /teams/5 don't exist as files in S3, so a page refresh would return 403.
// This sends them to /index.html, and React Router shows the right page.
// Paths with a file extension (/assets/index-abc.js, /favicon.svg) are served as they are.
// The /api/* behaviour doesn't use this function, so real API 404s stay 404s.
function handler(event) {
  var request = event.request;
  if (request.uri.indexOf('.') === -1) {
    request.uri = '/index.html';
  }
  return request;
}