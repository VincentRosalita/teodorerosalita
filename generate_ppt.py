from pptx import Presentation
from pptx.util import Inches, Pt, Emu
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN
from pptx.util import Inches, Pt

# Colors
DARK = RGBColor(0x1A, 0x1A, 0x2E)       # dark navy
ACCENT = RGBColor(0x00, 0xB4, 0xD8)     # cyan accent
WHITE = RGBColor(0xFF, 0xFF, 0xFF)
LIGHT_BG = RGBColor(0xF0, 0xF4, 0xF8)
GRAY = RGBColor(0x44, 0x44, 0x44)
GREEN = RGBColor(0x00, 0x96, 0x50)

prs = Presentation()
prs.slide_width = Inches(13.33)
prs.slide_height = Inches(7.5)

blank_layout = prs.slide_layouts[6]  # completely blank

def add_rect(slide, l, t, w, h, color, transparency=0):
    shape = slide.shapes.add_shape(1, Inches(l), Inches(t), Inches(w), Inches(h))
    shape.fill.solid()
    shape.fill.fore_color.rgb = color
    shape.line.fill.background()
    return shape

def add_text(slide, text, l, t, w, h, size, bold=False, color=WHITE, align=PP_ALIGN.LEFT, italic=False):
    txBox = slide.shapes.add_textbox(Inches(l), Inches(t), Inches(w), Inches(h))
    tf = txBox.text_frame
    tf.word_wrap = True
    p = tf.paragraphs[0]
    p.alignment = align
    run = p.add_run()
    run.text = text
    run.font.size = Pt(size)
    run.font.bold = bold
    run.font.italic = italic
    run.font.color.rgb = color
    return txBox

def add_bullet_box(slide, items, l, t, w, h, size=14, color=GRAY, title=None, title_color=DARK):
    txBox = slide.shapes.add_textbox(Inches(l), Inches(t), Inches(w), Inches(h))
    tf = txBox.text_frame
    tf.word_wrap = True
    if title:
        p = tf.paragraphs[0]
        p.alignment = PP_ALIGN.LEFT
        run = p.add_run()
        run.text = title
        run.font.size = Pt(size + 2)
        run.font.bold = True
        run.font.color.rgb = title_color
    for i, item in enumerate(items):
        p = tf.add_paragraph() if (title or i > 0) else tf.paragraphs[0]
        p.alignment = PP_ALIGN.LEFT
        p.space_before = Pt(4)
        run = p.add_run()
        run.text = f"  •  {item}"
        run.font.size = Pt(size)
        run.font.color.rgb = color

# ─────────────────────────────────────────────
# SLIDE 1 — Title
# ─────────────────────────────────────────────
slide = prs.slides.add_slide(blank_layout)
add_rect(slide, 0, 0, 13.33, 7.5, DARK)
add_rect(slide, 0, 5.8, 13.33, 1.7, ACCENT)

add_text(slide, "☕  InterCafe", 1, 1.2, 11, 1.2, 52, bold=True, color=WHITE, align=PP_ALIGN.CENTER)
add_text(slide, "Internet Cafe Management System", 1, 2.6, 11, 0.8, 26, bold=False, color=ACCENT, align=PP_ALIGN.CENTER)
add_text(slide, "A complete desktop solution for managing customers, sessions, memberships & payments",
         1.5, 3.5, 10, 0.8, 16, color=RGBColor(0xCC, 0xCC, 0xCC), align=PP_ALIGN.CENTER, italic=True)
add_text(slide, "Built with Java  •  SQLite  •  Swing", 1, 6.1, 11, 0.6, 14, color=WHITE, align=PP_ALIGN.CENTER)

# ─────────────────────────────────────────────
# SLIDE 2 — Overview
# ─────────────────────────────────────────────
slide = prs.slides.add_slide(blank_layout)
add_rect(slide, 0, 0, 13.33, 7.5, LIGHT_BG)
add_rect(slide, 0, 0, 13.33, 1.1, DARK)
add_text(slide, "System Overview", 0.4, 0.15, 12, 0.8, 28, bold=True, color=WHITE)

add_rect(slide, 0.4, 1.4, 3.8, 4.8, WHITE)
add_bullet_box(slide, [
    "Offline desktop app",
    "Runs on Windows",
    "SQLite local database",
    "No internet required",
    "Java + Swing UI",
], 0.6, 1.5, 3.5, 4.5, 15, GRAY, "What It Is", DARK)

add_rect(slide, 4.6, 1.4, 3.8, 4.8, WHITE)
add_bullet_box(slide, [
    "Internet cafe owners",
    "Admin / cashier staff",
    "Registered customers",
    "Small to medium cafes",
], 4.8, 1.5, 3.5, 4.5, 15, GRAY, "Who It's For", DARK)

add_rect(slide, 8.8, 1.4, 4.1, 4.8, WHITE)
add_bullet_box(slide, [
    "Auto billing per minute",
    "VIP membership rewards",
    "Real-time PC monitoring",
    "Role-based access",
    "Payment history tracking",
], 9.0, 1.5, 3.8, 4.5, 15, GRAY, "Key Benefits", DARK)

# ─────────────────────────────────────────────
# SLIDE 3 — System Flow
# ─────────────────────────────────────────────
slide = prs.slides.add_slide(blank_layout)
add_rect(slide, 0, 0, 13.33, 7.5, LIGHT_BG)
add_rect(slide, 0, 0, 13.33, 1.1, DARK)
add_text(slide, "How It Works", 0.4, 0.15, 12, 0.8, 28, bold=True, color=WHITE)

steps = [
    ("1", "Register /\nLogin", "User creates account\nor logs in"),
    ("2", "Admin\nSetup", "Admin adds customer\nprofile & top-up"),
    ("3", "Session\nStarts", "Balance deducted\nautomatically/min"),
    ("4", "Check\nOut", "Session ends,\nbalance saved"),
    ("5", "Recharge\nor VIP", "Customer tops up\nor buys VIP card"),
]

for i, (num, title, desc) in enumerate(steps):
    x = 0.5 + i * 2.5
    add_rect(slide, x, 1.6, 2.1, 2.0, DARK)
    add_text(slide, num, x, 1.65, 2.1, 0.6, 28, bold=True, color=ACCENT, align=PP_ALIGN.CENTER)
    add_text(slide, title, x, 2.2, 2.1, 0.8, 15, bold=True, color=WHITE, align=PP_ALIGN.CENTER)
    add_rect(slide, x, 3.7, 2.1, 1.5, WHITE)
    add_text(slide, desc, x + 0.05, 3.75, 2.0, 1.4, 13, color=GRAY, align=PP_ALIGN.CENTER)
    if i < 4:
        add_text(slide, "→", x + 2.1, 2.1, 0.4, 0.8, 22, bold=True, color=ACCENT, align=PP_ALIGN.CENTER)

add_text(slide, "Billing Rate: ₱15.00 / hour  •  Deducted every minute automatically",
         1, 5.5, 11, 0.6, 15, italic=True, color=GRAY, align=PP_ALIGN.CENTER)

# ─────────────────────────────────────────────
# SLIDE 4 — Admin Features
# ─────────────────────────────────────────────
slide = prs.slides.add_slide(blank_layout)
add_rect(slide, 0, 0, 13.33, 7.5, LIGHT_BG)
add_rect(slide, 0, 0, 13.33, 1.1, DARK)
add_text(slide, "Admin Features", 0.4, 0.15, 12, 0.8, 28, bold=True, color=WHITE)
add_text(slide, "ADMIN ROLE", 10.5, 0.2, 2.5, 0.6, 13, bold=True, color=ACCENT, align=PP_ALIGN.RIGHT)

panels = [
    ("Dashboard", ["View all customers", "Assign membership tiers", "Top-up balance by Card No.", "Live online PC counter"]),
    ("Monitor Users", ["Real-time session table", "Balance & spending per user", "Minutes used & cost", "Session status (running/stopped)"]),
    ("Payments", ["Record cash top-ups", "Issue VIP cards (Silver/Gold/Platinum)", "Auto-generate card no. & password", "Today's sales summary"]),
    ("Settings", ["Set cafe name & hourly rate", "Enable/disable PCs (1–10)", "VIP discount percentages", "Add staff accounts", "Change admin password"]),
]

for i, (title, items) in enumerate(panels):
    col = i % 2
    row = i // 2
    x = 0.4 + col * 6.5
    y = 1.4 + row * 2.8
    add_rect(slide, x, y, 6.1, 2.5, WHITE)
    add_rect(slide, x, y, 6.1, 0.45, DARK)
    add_text(slide, title, x + 0.15, y + 0.05, 5.8, 0.4, 15, bold=True, color=ACCENT)
    add_bullet_box(slide, items, x + 0.15, y + 0.5, 5.8, 1.9, 13, GRAY)

# ─────────────────────────────────────────────
# SLIDE 5 — User Features
# ─────────────────────────────────────────────
slide = prs.slides.add_slide(blank_layout)
add_rect(slide, 0, 0, 13.33, 7.5, LIGHT_BG)
add_rect(slide, 0, 0, 13.33, 1.1, DARK)
add_text(slide, "User / Customer Features", 0.4, 0.15, 12, 0.8, 28, bold=True, color=WHITE)
add_text(slide, "USER ROLE", 10.5, 0.2, 2.5, 0.6, 13, bold=True, color=ACCENT, align=PP_ALIGN.RIGHT)

features = [
    ("Profile Info", ["View personal account details", "Linked to customer profile"]),
    ("View Session & Time", ["See balance, spending & remaining time", "Session auto-starts on login", "Auto-stops when balance runs out"]),
    ("Recharge Card", ["Enter VIP card number & password", "Balance added instantly", "Card marked as used after redemption"]),
    ("Settings", ["Update email address", "Change password", "Toggle notifications & alerts", "Set preferred payment method"]),
    ("Check Out", ["Ends active session", "Logs out of the system"]),
]

for i, (title, items) in enumerate(features):
    col = i % 3
    row = i // 3
    x = 0.3 + col * 4.35
    y = 1.4 + row * 2.9
    add_rect(slide, x, y, 4.0, 2.6, WHITE)
    add_rect(slide, x, y, 4.0, 0.45, ACCENT)
    add_text(slide, title, x + 0.15, y + 0.05, 3.7, 0.4, 14, bold=True, color=WHITE)
    add_bullet_box(slide, items, x + 0.15, y + 0.5, 3.7, 2.0, 12, GRAY)

# ─────────────────────────────────────────────
# SLIDE 6 — Membership Tiers
# ─────────────────────────────────────────────
slide = prs.slides.add_slide(blank_layout)
add_rect(slide, 0, 0, 13.33, 7.5, DARK)
add_rect(slide, 0, 0, 13.33, 1.1, RGBColor(0x0D, 0x0D, 0x1A))
add_text(slide, "Membership Tiers", 0.4, 0.15, 12, 0.8, 28, bold=True, color=WHITE)

tiers = [
    ("NORMAL", "Free", "0%", "₱0", RGBColor(0x55, 0x55, 0x55), "Standard access\nNo discount"),
    ("SILVER VIP", "₱150", "5%", "₱5 off", RGBColor(0x8A, 0x8A, 0x8A), "Silver benefits\n5% session discount"),
    ("GOLD VIP", "₱200", "10%", "₱10 off", RGBColor(0xCC, 0xAA, 0x00), "Gold benefits\n10% session discount"),
    ("PLATINUM VIP", "₱250", "15%", "₱15 off", RGBColor(0x4A, 0x90, 0xD9), "Platinum benefits\n15% session discount"),
]

for i, (name, price, pct, amt, color, desc) in enumerate(tiers):
    x = 0.5 + i * 3.1
    add_rect(slide, x, 1.4, 2.8, 4.8, color)
    add_text(slide, name, x + 0.1, 1.55, 2.6, 0.7, 16, bold=True, color=WHITE, align=PP_ALIGN.CENTER)
    add_text(slide, price, x + 0.1, 2.4, 2.6, 0.7, 28, bold=True, color=WHITE, align=PP_ALIGN.CENTER)
    add_text(slide, "Card Price", x + 0.1, 3.0, 2.6, 0.4, 11, color=RGBColor(0xDD, 0xDD, 0xDD), align=PP_ALIGN.CENTER, italic=True)
    add_rect(slide, x + 0.3, 3.5, 2.2, 0.05, WHITE)
    add_text(slide, f"Discount: {pct}  ({amt})", x + 0.1, 3.65, 2.6, 0.5, 13, bold=True, color=WHITE, align=PP_ALIGN.CENTER)
    add_text(slide, desc, x + 0.1, 4.3, 2.6, 1.0, 12, color=RGBColor(0xEE, 0xEE, 0xEE), align=PP_ALIGN.CENTER, italic=True)

add_text(slide, "VIP cards are issued by admin and redeemed by the customer via Recharge Card",
         1, 6.5, 11, 0.5, 13, italic=True, color=RGBColor(0xAA, 0xAA, 0xAA), align=PP_ALIGN.CENTER)

# ─────────────────────────────────────────────
# SLIDE 7 — Database / ERD Summary
# ─────────────────────────────────────────────
slide = prs.slides.add_slide(blank_layout)
add_rect(slide, 0, 0, 13.33, 7.5, LIGHT_BG)
add_rect(slide, 0, 0, 13.33, 1.1, DARK)
add_text(slide, "Database Structure", 0.4, 0.15, 12, 0.8, 28, bold=True, color=WHITE)

tables = [
    ("users", "id, username, password, email, role"),
    ("customers", "id, full_name, membership_id, balance,\ntotal_topup, spending, user_id"),
    ("membership_levels", "id, name, discount_pct, discount_amount"),
    ("customer_sessions", "id, customer_id, user_id, start_ts,\nend_ts, minutes_used, cost"),
    ("payment_transactions", "id, customer_id, amount, method,\nis_applied, created_at"),
    ("vip_cards", "id, customer_id, tier_name, card_no,\ncard_password, is_used"),
]

for i, (tname, cols) in enumerate(tables):
    col = i % 3
    row = i // 3
    x = 0.35 + col * 4.3
    y = 1.35 + row * 2.85
    add_rect(slide, x, y, 4.0, 2.6, WHITE)
    add_rect(slide, x, y, 4.0, 0.45, DARK)
    add_text(slide, tname, x + 0.15, y + 0.05, 3.7, 0.4, 14, bold=True, color=ACCENT)
    add_text(slide, cols, x + 0.15, y + 0.55, 3.7, 1.9, 11, color=GRAY)

# ─────────────────────────────────────────────
# SLIDE 8 — Tech Stack
# ─────────────────────────────────────────────
slide = prs.slides.add_slide(blank_layout)
add_rect(slide, 0, 0, 13.33, 7.5, LIGHT_BG)
add_rect(slide, 0, 0, 13.33, 1.1, DARK)
add_text(slide, "Technology Stack", 0.4, 0.15, 12, 0.8, 28, bold=True, color=WHITE)

stack = [
    ("Java SE", "Core programming language\nfor all business logic and UI"),
    ("Java Swing", "Desktop GUI framework\nfor all forms and dashboards"),
    ("SQLite", "Lightweight local database\nno server setup required"),
    ("JDBC", "Java Database Connectivity\nfor all SQL operations"),
    ("rs2xml.jar", "Converts ResultSet to\nJTable model easily"),
    ("NetBeans IDE", "Form designer used\nfor UI layout (.form files)"),
]

for i, (tech, desc) in enumerate(stack):
    col = i % 3
    row = i // 3
    x = 0.5 + col * 4.2
    y = 1.4 + row * 2.7
    add_rect(slide, x, y, 3.8, 2.3, WHITE)
    add_rect(slide, x, y, 0.12, 2.3, ACCENT)
    add_text(slide, tech, x + 0.3, y + 0.2, 3.3, 0.6, 17, bold=True, color=DARK)
    add_text(slide, desc, x + 0.3, y + 0.85, 3.3, 1.2, 13, color=GRAY)

# ─────────────────────────────────────────────
# SLIDE 9 — Closing
# ─────────────────────────────────────────────
slide = prs.slides.add_slide(blank_layout)
add_rect(slide, 0, 0, 13.33, 7.5, DARK)
add_rect(slide, 0, 6.8, 13.33, 0.7, ACCENT)

add_text(slide, "Thank You", 1, 1.5, 11, 1.5, 54, bold=True, color=WHITE, align=PP_ALIGN.CENTER)
add_text(slide, "InterCafe — Internet Cafe Management System", 1, 3.2, 11, 0.7, 20, color=ACCENT, align=PP_ALIGN.CENTER)
add_text(slide, "Simple  •  Offline  •  Automated  •  Reliable",
         1, 4.1, 11, 0.6, 16, italic=True, color=RGBColor(0xCC, 0xCC, 0xCC), align=PP_ALIGN.CENTER)

prs.save("InterCafe_Presentation.pptx")
print("Done! InterCafe_Presentation.pptx has been created.")
