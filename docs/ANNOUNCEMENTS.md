# Tsuki announcements

Tsuki reads the public `announcements.json` feed from the dedicated `announcements-feed` branch. The app checks it when the app opens or returns to the foreground, with a six-hour throttle. It does not schedule background polling and does not post Android notifications while the app is closed.

## Publishing

The `Publish Tsuki Announcement` GitHub Actions workflow supports creating, updating, and deleting entries. It writes the feed on `announcements-feed`; no APK rebuild is needed.

The workflow must also be present on the repository's default branch before GitHub exposes its `workflow_dispatch` entry in the Actions UI. After the workflow is available there:

1. Open **Actions → Publish Tsuki Announcement → Run workflow**.
2. Choose create, update, or delete. Create requires a new ID, update requires an existing ID, and delete requires an existing ID.
3. Use a stable ID for each announcement. Updating an ID edits the existing post rather than creating a duplicate.
4. For create/update, provide a title and plain-text body. Choose Important, General, Update, or Maintenance.
5. Optionally provide a valid HTTPS link and timezone-aware ISO-8601 publication/expiry timestamps. Titles are limited to 160 characters and bodies to 8000 characters.

Announcements are plain text with optional HTTPS links. The app never interprets feed content as code or commands.

## Feed format

```json
{
  "announcements": [
    {
      "id": "2026-12-release-notes",
      "title": "Tsuki update",
      "body": "A new update is available.",
      "category": "update",
      "published_at": "2026-12-09T12:00:00Z",
      "expires_at": null,
      "url": "https://github.com/TsukiAndroid/Tsuki/releases"
    }
  ]
}
```

The app caches the last valid feed for offline viewing. The first successful fetch establishes the known announcement IDs, so existing posts do not trigger a surprise alert on first install. Later new IDs trigger a brief in-app Snackbar while Tsuki is foregrounded. Important announcements use a distinct alert message. The Snackbar can be dismissed normally; dismissing it does not mark posts as read. Open **Settings → Announcements** to read posts, which clears their unread state.
