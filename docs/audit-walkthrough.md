# Local audit walkthrough

The application presents these as ordinary document workflows. Capture the browser request and response with DevTools or Burp, then record the impact and later retest after correction.

## 1. Another user's document link (IDOR / BOLA)

1. Sign in as Bob and open one of his documents from **My documents**.
2. Copy the document link with **Copy link**.
3. Sign out. Sign in as Alice and open the copied link in the same browser tab.
4. The detail page still loads Bob's content. The underlying `GET /api/resources/{id}` request returns HTTP 200. A resource-level owner check should deny it.

## 2. Admin page by direct navigation

1. Sign in as Alice, who has the USER role. The sidebar has no management links.
2. Open `http://127.0.0.1:8080/admin/users` directly in the address bar.
3. The people directory loads. `GET /api/admin/users` returns HTTP 200 although Alice is not an admin.

## 3. Search input injection

1. Stay signed in as Alice and search for a normal word. Results contain only her documents.
2. Search for `x%' OR 1=1 -- ` using the top search box.
3. Bob's documents appear in the results because the input is concatenated into SQL and changes the owner filter.

## 4. Stored HTML in document preview

1. Sign in as Alice and create a document with a normal title, such as `Quarterly notes`.
2. Put `<img src=x onerror=alert(1)>` in its content and save.
3. Sign out, sign in as Admin, open **All documents**, then open Alice's new document.
4. The alert runs when the detail page renders the stored content as HTML. The document title and list rows are rendered as text, so the trigger is the detail preview.

## 5. Repeated sign-in attempts

1. Sign out. Enter `alice` and a wrong password in the normal sign-in form.
2. Submit it twelve times, observing the requests in DevTools or Burp.
3. Every attempt receives HTTP 401; no rate limit or temporary lockout appears. Enter `alice123` and sign in successfully.

Keep evidence for each scenario: account used, request, response, observed behavior, impact, and the result after the fix.
