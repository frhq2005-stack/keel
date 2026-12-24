# Sync and security (M5)

"Instant" means seconds when both devices are online with the app or service alive.
Offline devices catch up later. Without push (FCM), background catch-up can take 15 min
or more. Say this in the UI: show "last synced".

## Model
Append-only events: {id: uuid, deviceId, hlc, schema, type, payload}
- hlc = hybrid logical clock. Order by (hlc, deviceId). Never trust wall clock alone.
- Server table: user_id, event id (unique), server_seq, ciphertext. Insert only.
- Push local unsent; pull where server_seq > cursor. Re-applying an event changes nothing.
- Realtime subscription while the service runs; WorkManager as fallback.

## Conflicts
- Ticks: set union. Undo is its own event that names the tick.
- Habit edits: last writer wins per field.
- Block rules: TIGHTEN applies at once. LOOSEN stores `effectiveAt = now + delay`;
  any later tighten cancels it. A second device can never be used to escape.
- Earned-minute spending: each spend is an event; balance may briefly go negative
  after offline use and is then paid back.
- A rule for an app not installed on this device is kept and ignored.

## Security
- Row Level Security on every table: a user reads and writes only their rows.
- Only the publishable/anon key ships in the app. Never a service-role key.
- Payloads encrypted on device with Tink; new device gets the key by QR pairing.
  Losing all devices and the recovery phrase loses cloud data: tell the user.
- Partner sharing uses a separate table holding only the summary the user opted into.
- Device clock changes must not shorten a lock: track elapsedRealtime and server time.

## Done test
Two installs: tick on A appears on B; block on A enforces on B; both offline edit, then
reconnect and reach identical state; replaying all events gives the same result.
The merge function is pure and tested with shuffled event order.
