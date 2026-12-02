# Premium frontend update

This update replaces only:
- `src/main/resources/static/css/style.css`
- `src/main/resources/templates/index.html`
- `login.html`
- `register.html`
- `menu.html`
- `orders.html`
- `bill.html`
- `admin.html`
- `product-form.html`

All Java controllers, entities, repositories, database configuration and Maven dependencies are unchanged. Existing Thymeleaf expressions and form endpoints are retained.

## Apply to your existing project
1. Make a backup of your project.
2. Extract this ZIP.
3. Copy the `src/main/resources/static/css/style.css` file into the same path in your existing project, replacing the old file.
4. Copy all HTML files from `src/main/resources/templates/` into your existing `templates` folder, replacing files with matching names.
5. Do not replace your Java files or `application.properties`.
6. Restart the Spring Boot app and refresh the browser with Ctrl+F5.

## Customise
- Change the `Maison Dining` brand text in the HTML templates.
- Main theme colors are at the top of `style.css` under `:root`.
- The hero background image is set in the `.hero` CSS rule.
- Food cards use a decorative placeholder icon because the current Product model does not store image URLs. You can later add an image field to the Product model and wire it into the template if you want database-managed food photos.
