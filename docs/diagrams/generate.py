"""Builds the domain story and domain model images. Needs rsvg-convert and graphviz."""
import pathlib, subprocess
from xml.sax.saxutils import escape

ROOT = pathlib.Path(__file__).parent
U, S = "u", "s"
FA = str.maketrans("0123456789", "۰۱۲۳۴۵۶۷۸۹")

def a(who, verb, obj, to=None, prep="", cond=""):
    return (who, verb, obj, to, prep, cond)

def show(obj, cond=""):
    return a(S, "نمایش می‌دهد", obj, U, "به", cond)

# number, slug, title, actor name, main path, alternative paths (step label, activity)
STORIES = [
 (1, "register", "ثبت‌نام", "مهمان",
  [a(U,"وارد می‌کند","نام کاربری و رمز",S,"در"), a(S,"بررسی می‌کند","یکتایی و طول رمز"),
   a(S,"هش می‌کند","رمز عبور"), a(S,"ذخیره می‌کند","حساب کاربری"), show("پیام موفقیت")],
  [("2الف",show("پیام «الزامی است»","نام یا رمز خالی است")),
   ("2ب",show("پیام «رمز کوتاه است»","رمز کمتر از ۸ نویسه")),
   ("2ج",show("پیام «نام تکراری»","نام قبلاً ثبت شده"))]),
 (2, "login", "ورود", "مهمان",
  [a(U,"وارد می‌کند","نام کاربری و رمز",S,"در"), a(S,"بررسی می‌کند","حساب و هش رمز"),
   a(S,"آغاز می‌کند","نشست کاربر"), show("پیام ورود")],
  [("2الف",show("پیام خطای ورود","نام یا رمز نادرست؛ مهمان می‌ماند"))]),
 (3, "logout", "خروج", "کاربر",
  [a(U,"درخواست می‌کند","خروج",S,"از"), a(S,"پایان می‌دهد","نشست کاربر"), show("منوی مهمان")],
  [("4الف",show("پیام «وارد شوید»","عملیات ۴ تا ۱۲ پس از خروج"))]),
 (4, "create-list", "ایجاد فهرست", "کاربر",
  [a(U,"وارد می‌کند","نام فهرست",S,"در"), a(S,"بررسی می‌کند","طول و تکراری‌بودن نام"),
   a(S,"ذخیره می‌کند","فهرست"), show("شناسه فهرست")],
  [("2الف",show("پیام طول نام","نام خارج از ۱ تا ۴۰ نویسه")),
   ("2ب",show("پیام «نام تکراری»","کاربر این نام را دارد"))]),
 (5, "view-lists", "مشاهده فهرست‌ها", "کاربر",
  [a(U,"درخواست می‌کند","فهرست‌ها",S,"از"), a(S,"می‌شمارد","کارهای انجام‌نشده"),
   show("شناسه، نام و تعداد")],
  [("3الف",show("پیام «فهرستی ندارید»","کاربر فهرستی ندارد"))]),
 (6, "delete-list", "حذف فهرست", "کاربر",
  [a(U,"انتخاب می‌کند","شناسه فهرست",S,"در"), a(S,"بررسی می‌کند","مالکیت و خالی‌بودن"),
   a(S,"حذف می‌کند","فهرست"), show("پیام موفقیت")],
  [("2الف",show("پیام «مورد یافت نشد»","شناسه نیست یا مال دیگری است")),
   ("2ب",show("دلیل رد حذف","فهرست کار دارد"))]),
 (7, "add-task", "افزودن کار", "کاربر",
  [a(U,"انتخاب می‌کند","فهرست",S,"در"), a(U,"وارد می‌کند","عنوان، اولویت، مهلت",S,"در"),
   a(S,"بررسی می‌کند","مقادیر کار"), a(S,"ذخیره می‌کند","کار انجام‌نشده"), show("شناسه کار")],
  [("1الف",show("پیام «مورد یافت نشد»","فهرست متعلق به کاربر نیست")),
   ("3الف",show("پیام عنوان نامعتبر","عنوان خارج از ۱ تا ۸۰ نویسه")),
   ("3ب",show("پیام تاریخ نامعتبر","تاریخ نادرست یا گذشته"))]),
 (8, "view-tasks", "مشاهده کارهای فهرست", "کاربر",
  [a(U,"انتخاب می‌کند","فهرست",S,"در"), a(S,"می‌خواند","کارهای فهرست"),
   show("مشخصات کارها")],
  [("1الف",show("پیام «مورد یافت نشد»","فهرست متعلق به کاربر نیست")),
   ("3الف",show("عبارت «بدون مهلت»","کار مهلت ندارد")),
   ("3ب",show("پیام «کاری ندارد»","فهرست خالی است"))]),
 (9, "edit-task", "ویرایش کار", "کاربر",
  [a(U,"انتخاب می‌کند","کار",S,"در"), a(U,"وارد می‌کند","مقادیر جدید",S,"در"),
   a(S,"بررسی می‌کند","همه مقادیر"), a(S,"به‌روز می‌کند","کار"), show("پیام موفقیت")],
  [("1الف",show("پیام «مورد یافت نشد»","کار متعلق به کاربر نیست")),
   ("1ب",show("پیام «قابل ویرایش نیست»","کار انجام‌شده است")),
   ("2الف",a(U,"حذف می‌کند","مهلت کار",S,"در","حذف مهلت مجاز است")),
   ("3الف",show("پیام خطا","یک مقدار نامعتبر؛ هیچ تغییری ثبت نمی‌شود"))]),
 (10, "change-status", "تغییر وضعیت کار", "کاربر",
  [a(U,"انتخاب می‌کند","کار",S,"در"), a(U,"تعیین می‌کند","وضعیت جدید",S,"در"),
   a(S,"به‌روز می‌کند","وضعیت کار"), show("پیام موفقیت")],
  [("1الف",show("پیام «مورد یافت نشد»","کار متعلق به کاربر نیست")),
   ("3الف",show("پیام «همین وضعیت»","وضعیت جدید برابر فعلی است"))]),
 (11, "delete-task", "حذف کار", "کاربر",
  [a(U,"انتخاب می‌کند","کار",S,"در"), a(S,"می‌پرسد","تأیید حذف",U,"از"),
   a(U,"تأیید می‌کند","حذف",S,"در"), a(S,"حذف می‌کند","کار"), show("پیام موفقیت")],
  [("1الف",show("پیام «مورد یافت نشد»","کار متعلق به کاربر نیست")),
   ("3الف",a(U,"انصراف می‌دهد","حذف",S,"در","کار باقی می‌ماند"))]),
 (12, "overdue-tasks", "مشاهده کارهای عقب‌افتاده", "کاربر",
  [a(U,"درخواست می‌کند","کارهای عقب‌افتاده",S,"از"), a(S,"انتخاب می‌کند","انجام‌نشده‌های قبل از امروز"),
   a(S,"مرتب می‌کند","کارها (مهلت، سپس شناسه)"), show("کارها با نام فهرست")],
  [("4الف",show("پیام «کاری ندارید»","کار عقب‌افتاده‌ای نیست"))]),
]

def text(x, y, value, size=16, color="#1f2933", weight="normal"):
    return (f'<text x="{x}" y="{y}" font-family="DejaVu Sans" font-size="{size}" fill="{color}" '
            f'font-weight="{weight}" text-anchor="middle" direction="rtl">{escape(value)}</text>')

def person(x, y, name):
    return (f'<g stroke="#1f2933" stroke-width="3" fill="none"><circle cx="{x}" cy="{y-40}" r="14"/>'
            f'<path d="M{x} {y-26}V{y+12}M{x-24} {y-12}H{x+24}M{x} {y+12}L{x-18} {y+42}M{x} {y+12}L{x+18} {y+42}"/></g>'
            + text(x, y + 70, name, 20, weight="bold"))

def system(x, y):
    return (f'<g stroke="#1f2933" stroke-width="3" fill="#eef2f7"><rect x="{x-34}" y="{y-40}" width="68" height="50" rx="5"/>'
            f'<path d="M{x} {y+10}V{y+30}M{x-22} {y+32}H{x+22}"/></g>' + text(x, y + 70, "سامانه", 20, weight="bold"))

def arrow(x1, y1, x2, y2, label, t):
    lx, ly = x1 + (x2 - x1) * t, y1 + (y2 - y1) * t
    w = len(label) * 8.5 + 22
    return (f'<line x1="{x1}" y1="{y1}" x2="{x2}" y2="{y2}" stroke="#52606d" stroke-width="1.6" marker-end="url(#h)"/>'
            f'<rect x="{lx-w/2}" y="{ly-14}" width="{w}" height="28" rx="14" fill="white" stroke="#9aa5b1"/>'
            + text(lx, ly + 5, label, 15))

def draw(path, title, actor, activities):
    step = 130
    height = max(len(activities) * step + 150, 460)
    top = 110 + (height - 110 - len(activities) * step) / 2 + step / 2
    mid = 110 + (height - 110) / 2
    pos = {U: (1230, mid), S: (170, mid)}
    out = [f'<svg xmlns="http://www.w3.org/2000/svg" width="1400" height="{height}">',
           '<defs><marker id="h" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="8" markerHeight="8" orient="auto">'
           '<path d="M0 0L10 5L0 10z" fill="#52606d"/></marker></defs>',
           '<rect width="100%" height="100%" fill="white"/>', text(700, 55, title, 28, weight="bold")]
    for i, (label, (who, verb, obj, to, prep, cond)) in enumerate(activities):
        y = top + i * step
        # Edge of the object box that faces each actor.
        side = {U: 815, S: 585}
        edge = {U: 1180, S: 220}
        out.append(arrow(edge[who], pos[who][1], side[who], y, f"{label.translate(FA)}) {verb}", 0.7))
        if to:
            out.append(arrow(side[to], y, edge[to], pos[to][1], prep, 0.28))
        out.append(f'<path d="M585 {y-30}H793L815 {y-8}V{y+30}H585Z M793 {y-30}V{y-8}H815" fill="#fff8e1" stroke="#b7791f" stroke-width="1.8"/>')
        out.append(text(700, y + 6, obj, 15))
        if cond:
            out.append(text(700, y + 51, "شرط: " + cond, 13, "#b42318"))
    out += [person(*pos[U], actor), system(*pos[S]), "</svg>"]
    path.with_suffix(".svg").write_text("".join(out), encoding="utf-8")
    subprocess.run(["rsvg-convert", str(path.with_suffix(".svg")), "-o", str(path.with_suffix(".png"))], check=True)

for n, slug, title, actor, main, alternatives in STORIES:
    base = ROOT / "domain-stories" / f"{n:02d}-{slug}"
    heading = f"داستان {str(n).translate(FA)}: {title}"
    draw(base.with_name(base.name + "-main"), heading + " (مسیر اصلی)", actor,
         [(str(i), act) for i, act in enumerate(main, 1)])
    draw(base.with_name(base.name + "-alternative"), heading + " (مسیرهای جایگزین)", actor, alternatives)

def box(name, stereotype, fields, methods=(), color="#eef2f7"):
    rows = lambda items: "".join(f'<TR><TD ALIGN="LEFT">{escape(i)}</TD></TR>' for i in items) or "<TR><TD> </TD></TR>"
    head = f"«{stereotype}»<BR/><B>{name}</B>"
    return (f'{name} [label=<<TABLE BORDER="0" CELLBORDER="1" CELLSPACING="0">'
            f'<TR><TD BGCOLOR="{color}">{head}</TD></TR>'
            f'<TR><TD><TABLE BORDER="0">{rows(fields)}</TABLE></TD></TR>'
            f'<TR><TD><TABLE BORDER="0">{rows(methods)}</TABLE></TD></TR></TABLE>>];')

VO = "#fff8e1"
dot = ["digraph model {", 'graph [rankdir=TB, nodesep=0.6, ranksep=0.9, dpi=130, fontname="DejaVu Sans"];',
       'node [shape=plain, fontname="DejaVu Sans", fontsize=11];', 'edge [fontname="DejaVu Sans", fontsize=11];',
 box("User", "entity", ["- id: long", "- username: Username", "- passwordHash: PasswordHash"]),
 box("TodoList", "entity", ["- id: long", "- ownerId: long", "- name: ListName"], ["+ isOwnedBy(userId: long): boolean"]),
 box("Task", "entity", ["- id: long", "- listId: long", "- title: TaskTitle", "- priority: Priority", "- dueDate: DueDate [0..1]", "- done: boolean"],
     ["+ edit(title: TaskTitle, priority: Priority, dueDate: DueDate): Task", "+ withStatus(done: boolean): Task", "+ isOverdue(today: LocalDate): boolean"]),
 box("Username", "value object", ["- value: String"], color=VO),
 box("NewPassword", "value object", ["- value: String"], color=VO),
 box("PasswordHash", "value object", ["- value: String"], color=VO),
 box("ListName", "value object", ["- value: String"], color=VO),
 box("TaskTitle", "value object", ["- value: String"], color=VO),
 box("DueDate", "value object", ["- date: LocalDate"], ["+ fromTodayOn(date: LocalDate, today: LocalDate): DueDate {static}", "+ isBefore(day: LocalDate): boolean"], color=VO),
 box("Priority", "enumeration", ["LOW", "MEDIUM", "HIGH"], color=VO),
 'User -> TodoList [label="owns", taillabel="1", headlabel="0..*", arrowhead=none];',
 'TodoList -> Task [label="contains", taillabel="1", headlabel="0..*", arrowhead=none];',
]
for owner, parts in {"User": ["Username", "PasswordHash"], "TodoList": ["ListName"],
                     "Task": ["TaskTitle", "DueDate", "Priority"]}.items():
    for part in parts:
        optional = "0..1" if part == "DueDate" else "1"
        dot.append(f'{owner} -> {part} [dir=back, arrowtail=diamond, headlabel="{optional}"];')
dot.append('NewPassword -> PasswordHash [style=dashed, label="hashed into"];')
dot.append("}")
model = ROOT / "domain-model" / "domain-model"
model.with_suffix(".dot").write_text("\n".join(dot), encoding="utf-8")
subprocess.run(["dot", "-Tpng", str(model.with_suffix(".dot")), "-o", str(model.with_suffix(".png"))], check=True)
