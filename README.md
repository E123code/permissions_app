# Permissions App: Conditional Login

An Android app with a login screen that lets you in only when the phone
meets a set of conditions read from the device.

## Login conditions
1. **Password:** the current battery percentage
2. **Auto-rotate** is off
3. **Dark theme** is on
4. **Headphones** are connected (wired, USB or Bluetooth)
5. **Silent mode** is on
6. **calendar event** exists today (requires calendar permission)

The login screen shows each condition with ✅ or ❌ and updates when
you return to the app. When all conditions pass, a welcome screen opens.

## How to log in
1. Turn off auto-rotate (quick settings panel)
2. Turn on dark theme (Settings → Display)
3. Connect headphones
4. Switch the phone to silent
5. Add any event for today in the calendar app
6. Type the current battery percentage as the password and press Login

## How each condition is checked
| Condition | Android API |
|---|---|
| Battery % password | `BatteryManager.BATTERY_PROPERTY_CAPACITY` |
| Auto-rotate off | `Settings.System.ACCELEROMETER_ROTATION` |
| Dark theme | `Configuration.UI_MODE_NIGHT_MASK` |
| Headphones | `AudioManager.getDevices()` output types |
| Silent mode | `AudioManager.ringerMode` |
| Calendar event today | `CalendarContract.Instances` query (READ_CALENDAR) |
