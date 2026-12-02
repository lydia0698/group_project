# Application icons

The Smart Kitchen Assistant icons are dependency-free vector line drawings
implemented in `src/view/components/AppIcon.java`. They are original project
assets and do not copy or bundle a third-party icon library.

Drawing the icons through Java2D keeps them sharp on high-DPI screens and avoids
runtime resource-path differences between IntelliJ and packaged applications.
Ingredient keyword-to-icon mapping is kept in
`src/view/components/IngredientIconMapper.java`.
