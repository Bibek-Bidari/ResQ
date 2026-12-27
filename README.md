# ResQ
Group project developed by five Computing students.

## Firebase Realtime Database Notes (`resq-4afb2`)

- **Project ID:** `resq-4afb2`
- **Project Number:** `584546434686`
- **Realtime Database URL:** `https://resq-4afb2-default-rtdb.firebaseio.com`
- **Storage Bucket:** `resq-4afb2.firebasestorage.app`

### Database Nodes

Currently referenced in this `ResQ` repository:
- `resq_users` — user profiles (read by `SettingsRepoImpl`, `DashboardRepoImpl`)
- `emergency_services` — nearby emergency service entries (observed by `DashboardRepoImpl`)
- `helpdesk_messages` — support/helpdesk submissions (`SupportRepoImpl`)

Additional nodes referenced in `ResQ-Collaboration` (for upcoming sprint integrations):
- `police_officers` — police officer registrations, verification status, and on-duty state
- `supervisor_invites` — supervisor invitation records
- `super_admin_activities` — super admin audit/activity log
- `incident_reports` — submitted emergency incident reports
- `ambulance_requests` — ambulance request records
- `map_markers` — map marker entries

> Keep credentials and API keys out of documentation; configure Firebase via `app/google-services.json`.
