# Nani's Rasoi — Stall POS

A lightweight, installable, offline-first point-of-sale app designed for a single-device food stall. It uses plain HTML/CSS/JavaScript, IndexedDB, a locally bundled QR encoder, and a custom lightweight XLSX/PDF generator. No server, account, payment gateway, or external API is required for day-to-day billing.

## Start on Windows (recommended)

1. Extract the ZIP to a folder, for example `D:\Nanis-Rasoi-POS`.
2. Double-click `run-windows.bat`.
3. The app opens at `http://localhost:8080`.
4. Use Chrome or Edge. In the browser menu, choose **Install app** / **Install Nani's Rasoi POS** to add it to your desktop.

Do not open `index.html` directly using `file://`. IndexedDB and offline PWA features require localhost or HTTPS.

Alternative, from PowerShell in this folder:

```powershell
py -m http.server 8080
```

Then visit `http://localhost:8080`.

## First-time setup

1. Open **Settings** and set the brand name, UPI ID, UPI payer name, and contact phone.
2. Open **Menu** to add your products. Each product can have multiple units, with a price and optional stock count for each unit. The sample products are editable starter examples—replace them with your real menu/prices before selling.
3. Use **Download full backup** in Settings to save a copy of your local data.
4. Test a small order and verify the QR shows the correct payee and amount. Do not use a real payment until the UPI ID is verified.

## Checkout

- Tap products to add them to the cart; adjust quantities.
- Enter a discount or directly adjust the final payable amount.
- Enter the customer's name and, when sharing via WhatsApp, their mobile number.
- Select Cash or UPI QR.
- Use **Back to POS** before continuing to return to the cart and correct the selected items.
- For UPI, scan the QR and **verify the payment in your UPI app/bank** before pressing Payment confirmed. The app cannot independently verify bank payments.
- The order is saved before sharing. Cash checkout lets you select the payment status; UPI status is confirmed in the QR step.
- On Android, **Ebill + Caption** in Bill ready and **Send PDF + Caption** in Orders pass the PDF and message together in one share intent and try to open a direct chat for the entered number, including unsaved numbers. They use WhatsApp's undocumented `jid` intent extra, so behavior may vary by WhatsApp version. WhatsApp may ignore or separate text captions on PDF documents; Android intents cannot guarantee that WhatsApp combines them. If direct routing is unavailable, the fallback chooser keeps both in the same share request. Use **Send Greetings** only when you intentionally want a separate text message.
- Bill ready and Orders use the same **Send PDF + Caption** action. WhatsApp may omit text captions on PDFs.

In a standard browser/PWA, direct WhatsApp routing with a file is unavailable: the WhatsApp action opens a text-only order chat, while PDF sharing uses the browser share sheet or downloads the file.

## Orders and reports

- Orders are searchable by bill, customer and phone, and filterable by date.
- Orders can be edited or deleted; deleting an order restores its tracked stock.
- **Send PDF + Caption** sends the bill and attempts its caption, using the same action as the Bill ready dialog.
- Export selected day or all sales to a genuine `.xlsx` workbook with **Orders**, **Items**, and **Daily Summary** sheets.
- Android opens a system picker to choose where to save exported files. Browsers use a save picker when available, otherwise the browser's normal download behavior.
- The daily summary separates paid cash, paid UPI and pending amounts.
- Customer list includes purchase count and history.

## Backups and data location

All configuration, products, orders and customers are saved in IndexedDB in the browser on this device. This makes checkout fast and usable offline, but **it is not cloud sync**. Data will not automatically appear on another device or browser profile, and clearing browser site data may erase it.

At the end of each day:

1. Click **Download full backup** in Settings and keep the JSON file safely.
2. Export the day's Excel report.
3. Keep the same device and browser profile for the entire stall.

The Restore backup option replaces the current local records with the backup's records.

## Hosting

This is a static website/PWA. It can be deployed to Vercel, Netlify, or any static HTTPS host by uploading the project folder. `vercel.json` includes basic security headers. If hosted, the local database remains tied to that exact site origin and browser/device; hosting does not create a shared cloud database.

## Files

- `index.html` — app entry
- `app.js` — POS, IndexedDB, QR, PDF and Excel logic
- `styles.css` — responsive interface
- `vendor/qr-bundle.js` — bundled QR encoder
- `sw.js` — offline cache
- `manifest.json` — installable PWA metadata
- `run-windows.bat` — local Windows launcher

## Privacy and operational notes

- Customer names and phone numbers remain in the local browser database unless you export/share them.
- Keep the device locked when not attending the stall.
- QR is a UPI payment intent only; it is not proof of payment.
- The generated bill is a simple customer receipt, not a GST-compliant tax invoice. Add applicable GST registration/tax details and obtain professional guidance if you need tax invoices.
- This version is optimized for one operator/device. For multiple counters, staff accounts, central backups or cross-device history, add a secured backend and authentication in a later version.

## Third-party notice

The QR encoder source in `vendor/` is based on Kazuhiko Arase's QR Code implementation, distributed under the MIT license. See `THIRD-PARTY-NOTICES.txt`.
