# Google Play Console Data Safety Form Declaration

Use this guide to complete the **Data Safety** questionnaire in Google Play Console for `com.xx.wishyouwere`:

## Questionnaire Responses

### 1. Data Collection and Security
- **Does your app collect or share any of the required user data types?**  
  👉 **Yes** (Only standard Advertising ID collected by Google AdMob SDK for ad serving).
- **Is all of the user data collected by your app encrypted in transit?**  
  👉 **Yes** (All HTTPS network requests use TLS/SSL encryption).
- **Do you provide a way for users to request that their data be deleted?**  
  👉 **Yes** (Users can delete all local data by clearing app storage or uninstalling).

### 2. Data Types Collected & Shared

#### Category: Device or other IDs
- **Data Type:** Device or other IDs (Advertising ID)
- **Collected:** Yes (by Google AdMob SDK)
- **Shared:** Yes (with Google AdMob for advertising)
- **Ephemeral processing:** No
- **Required or Optional:** Optional (AdMob ads can be toggled off)
- **Purposes:** Advertising / Marketing

---

## 3. App Permissions Declaration
- `android.permission.INTERNET`: Required for fetching Wikimedia Commons photos and AdMob ads.
- `android.permission.ACCESS_NETWORK_STATE`: Required for checking internet connectivity.
