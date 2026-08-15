# Design System de GeoGas

Sistema de diseño en miniatura de la app. Objetivo: consistencia tipográfica,
escala cromática con jerarquía y componentes con estilos unificados.

## 1. Color

Escalas HSL extraídas de Tailwind (hue 217 = azul brand; hue 215 = slate neutro).
Los tonos claros rotan hacia el amarillo y los oscuros hacia el azul para
mantener la saturación viva a lo largo de la escala (Refactoring UI §5).

### Brand (azul, `brand_*`)
| Token | Hex | Uso |
|-------|-----|-----|
| brand_50 | #EFF6FF | Fondos de sección sobre blanco |
| brand_100 | #DBEAFE | Chips/badges suaves |
| brand_200/300 | #BFDBFE / #93C5FD | Bordes de foco y states hover |
| brand_500 | #3B82F6 | Tint de iconos, texto acento |
| brand_600 | #2563EB | Acciones primarias (colorPrimary) |
| brand_700 | #1D4ED8 | Fondos de header/splash (colorPrimaryDark) |
| brand_800/900 | #1E40AF / #1E3A8A | Extremo oscuro de gradientes |

### Neutros (slate, `neutral_*`)
Grises teñidos con el hue del brand para un aspecto premium (no usar gris puro).
50 = fondo app; 100 = superficies elevadas; 200/300 = bordes y separadores;
500 = texto secundario; 900 = texto primario.

### Estados semánticos (precio)
| Token | Hex | Uso |
|-------|-----|-----|
| price_cheap / _bg | #10B981 / #D1FAE5 | Precio barato (texto / fondo del badge) |
| price_medium / _bg | #F59E0B / #FEF3C7 | Precio medio |
| price_expensive / _bg | #EF4444 / #FEE2E2 | Precio caro |

Reglas: el texto de precio usa el color del estado, nunca "todo verde". El badge
usa `_bg` como fondo y el estado como texto. El precio destacado (héroe) siempre
indica qué combustible destaca (caption bajo la etiqueta "Precio destacado"): un
precio sin contexto de combustible obliga al usuario a adivinar (ch01).

## 2. Tipografía

Escala tokenizada en `TextAppearance.GeoGas.*` (themes.xml). Usar siempre los
tokens; los tamaños en sp se sobrescriben solo por motivos de jerarquía en
superficies oscuras (se mantiene el tamaño, se cambia el color).

| Token | Tamaño | Peso | Uso |
|-------|--------|------|-----|
| Display | 32sp | Bold | Nombre de app en splash |
| Headline | 24sp | Bold | Títulos de pantalla completa |
| Title | 20sp | Bold | Títulos de panel y toolbar |
| Subtitle | 16sp | Medium | Listas, radios, items de dropdown |
| Body | 14sp | Regular | Texto de uso general, descripciones |
| Caption | 12sp | Regular | Metadatos, contador, ayudas |
| CaptionSmall | 11sp | Bold | Versiones, badges |
| Section | 14sp | Bold | Encabezados de sección |
| SectionHeader | 16sp | Bold | Encabezados de cabecera (sobre oscuro) |
| Price | 28sp | Bold | Precios destacados en detalles |

Todos los tokens con `lineSpacingMultiplier` 1.3 para aire vertical.

## 3. Espaciado y geometría

- Rejilla base de **4dp**; los márgenes/paddings usan múltiplos (8, 12, 16, 24, 32).
- Paneles: `paddingHorizontal 16dp`.
- Headers de panel: `minHeight 56dp` (40dp de contenido + 16dp de padding vertical).
- Iconos en barras de acción: **24dp**; iconos decorativos de estado: 56dp.
- Esquinas: cards 16dp, botones pill (cornerRadius 28dp), campos 12dp.

## 4. Elevación y superficies

- Fondo app: neutral_50 (sin sombras innecesarias sobre fondo claro).
- Superficies flotantes: `surfaceColorGlass` (neutral_50 al 90% + cardElevation 16dp).
- Headers: gradiente `header_gradient` (brand_600 → brand_700) con texto blanco.
- Splash: gradiente diagonal brand_700 → brand_900.

## 5. Estados de interacción

- Foco de campo: tinte brand al 12% + stroke brand 2dp (suave, sin animaciones bruscas).
- Chips activos: fondo brand_100 + texto brand_700 (badge suave, no relleno saturado).
- CTA outline: stroke brand + texto brand, sin relleno (reserva brand_600 para primarias).

## 6. Estados vacíos y errores

- Lista sin resultados: icono del dominio (ic_gas_station) tintado neutral_300 a 56dp,
  título descriptivo, subtítulo y CTA de recuperación ("Limpiar filtros").
- Nunca usar emojis como iconos funcionales; siempre vectores (`ic_*`).

## 7. Superficies oscuras (splash, headers)

- Texto primario sobre oscuro: `textOnDark` (neutral_100). Nunca `textColorSecondary`
  (gris slate sobre azul oscuro no alcanza contraste).
- Texto secundario sobre oscuro: `textOnDarkMuted` (blanco al 27%).
- Barra de progreso: track `textOnDarkMuted`, progreso `colorAccent` (ámbar) para dar
  un punto cálido de personalidad sobre el azul.
