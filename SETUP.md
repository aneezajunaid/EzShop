# EzShop - Android E-Commerce App
## Setup Instructions

---

## ✅ Step 1: Create Firebase Project

1. Go to https://console.firebase.google.com
2. Click **"Add Project"** → name it **"EzShop"**
3. Disable Google Analytics (optional) → Click **"Create Project"**

---

## ✅ Step 2: Add Android App to Firebase

1. In Firebase Console → click the **Android icon** (add app)
2. Package name: **`com.ezshop.app`**
3. App nickname: **EzShop**
4. Click **"Register App"**
5. **Download `google-services.json`**
6. **Replace** the placeholder `app/google-services.json` with the real one you downloaded

---

## ✅ Step 3: Enable Firebase Services

In Firebase Console, enable these:

### Authentication
- Go to **Authentication → Sign-in method**
- Enable **Email/Password**

### Firestore Database
- Go to **Firestore Database → Create database**
- Choose **"Start in test mode"** (for development)
- Select your region → **Enable**

### Storage (optional, for product images)
- Go to **Storage → Get Started**
- Choose test mode → Done

---

## ✅ Step 4: Firestore Security Rules (Test Mode)
```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if true;
    }
  }
}
```
> ⚠️ This is for development only. Secure before production.

---

## ✅ Step 5: Open in Android Studio

1. Open **Android Studio**
2. Click **"Open"** → select the `ezshop` folder
3. Wait for Gradle sync to complete
4. Run the app on an emulator or device (API 24+)

---

## ✅ Step 6: First Launch

- The app will auto-seed **8 sample products** into Firestore on first launch
- Register a new account → explore the app
- Try: Browse products → Add to Cart → Checkout → View Orders

---

## 📱 Screens Included

| Screen | Description |
|--------|-------------|
| Splash | 2-second branded loading screen |
| Login | Email/password Firebase Auth |
| Register | Create account, saved to Firestore |
| Home | Balance card, categories, banners, best sellers |
| Explore | Search + filter, categories, trending products |
| Product Detail | Images, specs, colors, reviews, Add to Cart |
| My Cart | Product list, qty controls, total |
| Checkout | Shipping, promo code, payment method |
| Order History | All past orders with status |
| Profile | User info, stats, sign out |

---

## 🔥 Firebase Collections

| Collection | Purpose |
|-----------|---------|
| `users` | User profiles (name, email, balance) |
| `products` | Product catalog (auto-seeded) |
| `cart` | Cart items per user |
| `orders` | Placed orders |
| `reviews` | Product reviews |

---

## 🛠️ Tech Stack

- **Language**: Java
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)
- **Backend**: Firebase Auth + Firestore + Storage
- **Image Loading**: Glide 4.16
- **UI**: Material Design 3 Components
- **Dots Indicator**: DotsIndicator library

---

## ⚠️ Troubleshooting

- **Gradle sync fails**: Make sure you replaced `google-services.json` with the real one
- **App crashes on launch**: Check that Firestore is enabled in test mode
- **Products not loading**: Check internet connection and Firestore rules
