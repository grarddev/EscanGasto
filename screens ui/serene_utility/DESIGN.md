---
name: Serene Utility
colors:
  surface: '#faf9fa'
  surface-dim: '#dadadb'
  surface-bright: '#faf9fa'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f4f3f4'
  surface-container: '#eeeeee'
  surface-container-high: '#e8e8e9'
  surface-container-highest: '#e3e2e3'
  on-surface: '#1a1c1d'
  on-surface-variant: '#42484b'
  inverse-surface: '#2f3131'
  inverse-on-surface: '#f1f0f1'
  outline: '#72787b'
  outline-variant: '#c1c7cb'
  surface-tint: '#446370'
  primary: '#446370'
  on-primary: '#ffffff'
  primary-container: '#96b6c5'
  on-primary-container: '#294855'
  inverse-primary: '#abcbdb'
  secondary: '#4c626a'
  on-secondary: '#ffffff'
  secondary-container: '#cfe6f1'
  on-secondary-container: '#526871'
  tertiary: '#7a573c'
  on-tertiary: '#ffffff'
  tertiary-container: '#d4a888'
  on-tertiary-container: '#5c3d24'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#c7e8f7'
  primary-fixed-dim: '#abcbdb'
  on-primary-fixed: '#001f29'
  on-primary-fixed-variant: '#2c4b58'
  secondary-fixed: '#cfe6f1'
  secondary-fixed-dim: '#b3cad4'
  on-secondary-fixed: '#071e26'
  on-secondary-fixed-variant: '#344a52'
  tertiary-fixed: '#ffdcc4'
  tertiary-fixed-dim: '#ebbd9c'
  on-tertiary-fixed: '#2d1502'
  on-tertiary-fixed-variant: '#5f4027'
  background: '#faf9fa'
  on-background: '#1a1c1d'
  surface-variant: '#e3e2e3'
typography:
  headline-lg:
    fontFamily: Manrope
    fontSize: 32px
    fontWeight: '700'
    lineHeight: 40px
    letterSpacing: -0.02em
  headline-lg-mobile:
    fontFamily: Manrope
    fontSize: 24px
    fontWeight: '700'
    lineHeight: 32px
    letterSpacing: -0.02em
  headline-md:
    fontFamily: Manrope
    fontSize: 20px
    fontWeight: '600'
    lineHeight: 28px
  body-lg:
    fontFamily: Manrope
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  body-sm:
    fontFamily: Manrope
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
  label-caps:
    fontFamily: Hanken Grotesk
    fontSize: 12px
    fontWeight: '600'
    lineHeight: 16px
    letterSpacing: 0.05em
  price-display:
    fontFamily: Manrope
    fontSize: 28px
    fontWeight: '700'
    lineHeight: 34px
    letterSpacing: -0.01em
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  base: 8px
  xs: 4px
  sm: 12px
  md: 24px
  lg: 40px
  xl: 64px
  margin-mobile: 20px
  gutter-mobile: 16px
---

## Brand & Style

The design system is centered on "Serene Utility"—a philosophy that transforms the often stressful task of expense tracking into a calm, frictionless experience. The target audience includes frequent travelers, small business owners, and organized individuals who value efficiency without visual clutter.

The aesthetic follows a **refined minimalism** mixed with **soft-tactile** elements. By utilizing a muted, organic color palette and generous whitespace, the UI reduces cognitive load. The emotional response should be one of order, cleanliness, and reliability. High-quality typography and soft layering replace aggressive borders, creating a professional yet approachable atmosphere.

## Colors

The palette is derived from natural, desaturated tones to ensure a soothing user interface.

- **Primary (#96B6C5):** Used for critical actions, active states, and primary buttons. It provides enough contrast against the background while maintaining the soft aesthetic.
- **Secondary (#ADC4CE):** Reserved for subtle grouping, such as card backgrounds or secondary section containers.
- **Accent/Highlight (#EEE0C9):** A warm beige used exclusively for categorization and emphasis. It serves as a visual "highlighter" that doesn't compete with the primary blue.
- **Background (#F1F0E8):** A warm off-white that serves as the canvas, reducing the harshness of pure white to prevent eye strain during long sessions.

## Typography

This design system utilizes **Manrope** for its modern, geometric yet approachable structure. It excels in both large headings and dense data layouts. For metadata and labels, **Hanken Grotesk** is used to provide a slight technical contrast.

- **Headlines:** Use tight letter-spacing and bold weights to create clear hierarchy.
- **Body Text:** Use a darker neutral color (#2D3436) for primary content and a muted version (#636E72) for secondary descriptions.
- **Numerical Data:** Price displays should always use the `price-display` token to ensure financial figures are the most prominent element on the screen.

## Layout & Spacing

The layout philosophy is **spacious and fluid**. Given the mobile-first nature of the application, the system relies on a dynamic padding model rather than a rigid column grid.

- **Safe Zones:** Always maintain a minimum `margin-mobile` of 20px on the left and right edges of the screen.
- **Vertical Rhythm:** Use `md` (24px) spacing between distinct cards or sections. Use `sm` (12px) for elements within a card.
- **Negative Space:** Content should "breathe." Avoid filling every pixel; use `lg` (40px) or `xl` (64px) white space to separate the header/summary area from the list of recent transactions.

## Elevation & Depth

Hierarchy is established through **Ambient Shadows** and **Tonal Layering**. 

- **Level 0 (Background):** The base layer uses the `#F1F0E8` background color.
- **Level 1 (Cards):** Surfaces use a pure white (`#FFFFFF`) or the Secondary color (`#ADC4CE`) with a soft, diffused shadow: `0px 10px 30px rgba(150, 182, 197, 0.15)`. The shadow color should be a tinted version of the primary blue to maintain color harmony.
- **Level 2 (Floating Elements):** The FAB and active modals use a more pronounced shadow to indicate higher elevation: `0px 15px 35px rgba(0, 0, 0, 0.1)`.
- **Level 3 (Overlays):** Backdrop blurs (15px sigma) are used behind modals to maintain context without visual noise.

## Shapes

The design system employs a **Rounded** shape language to evoke friendliness and safety.

- **Standard Containers:** Use `rounded-lg` (1rem / 16px) for all primary cards and input fields.
- **Small Elements:** Use `rounded` (0.5rem / 8px) for buttons and notification toasts.
- **Pill Elements:** Category chips and the FAB must use `rounded-xl` or full 100px radius to create a distinct "pill" or "circle" silhouette, separating them from the structural containers.

## Components

- **Primary Buttons:** Solid `#96B6C5` fill with white text. High-padding (16px vertical) and `rounded-lg` corners.
- **Category Chips:** Small, pill-shaped components with `#EEE0C9` background and `#2D3436` text. Used for "Food," "Travel," or "Utilities."
- **Cards:** White or `#ADC4CE` backgrounds with a 16px radius and the soft ambient shadow defined in Elevation. 
- **Bottom Navigation:** A persistent bar with a white background and 5 outline-style icons. The active icon is highlighted using the primary `#96B6C5`.
- **Floating Action Button (FAB):** A perfect circle located at the bottom center or bottom right. It uses the primary color and a "plus" or "camera" icon.
- **Input Fields:** Soft grey borders (1px) that transition to the primary color when focused. High internal padding for a "premium" feel.
- **List Items:** Separated by whitespace rather than dividers. Each receipt entry should feel like its own mini-card.