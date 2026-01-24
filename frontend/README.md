# UniPay React Frontend

## Prerequisites
- Node.js 18+

## Run locally
```
cd frontend
npm install
npm start
```

The app runs on http://localhost:5173 by default and proxies `/api` requests to `http://localhost:8080`.

### Optional: set API base URL
If you deploy the frontend separately, set `VITE_API_BASE_URL` in your environment:
```
VITE_API_BASE_URL=http://localhost:8080
```

## Notes
- Login with the demo accounts listed in the main README.
- Ensure the Java backend is running before signing in.
