"""Generate the relationship overview PDF using ReportLab and local Arial fonts.

The full column-level Mermaid diagram is maintained in docs/So-do-va-thiet-ke.md.
"""
from pathlib import Path
from reportlab.pdfgen import canvas
from reportlab.lib.colors import HexColor, white
from reportlab.lib.pagesizes import A3, landscape
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont

DEST=Path(__file__).with_name('ERD-quan-he-hien-tai.pdf')
pdfmetrics.registerFont(TTFont('ArialVN','C:/Windows/Fonts/arial.ttf'))
pdfmetrics.registerFont(TTFont('ArialVNBold','C:/Windows/Fonts/arialbd.ttf'))
W,H=landscape(A3)
c=canvas.Canvas(str(DEST),pagesize=(W,H))
c.setTitle('House Rental Finder - ERD quan he hien tai')
ink=HexColor('#173B37'); green=HexColor('#147366'); muted=HexColor('#526B62')
line=HexColor('#AEC6B8'); panel=HexColor('#F5F8F3'); body=HexColor('#E1EEE5')
c.setFillColor(white); c.rect(0,0,W,H,fill=1,stroke=0)
c.setFillColor(ink); c.setFont('ArialVNBold',23); c.drawString(35,H-45,'House Rental Finder  /  Sơ đồ quan hệ')
c.setFont('ArialVN',10.2); c.setFillColor(muted)
c.drawString(35,H-65,'Mỗi khung mô tả một nhóm quan hệ; tên bảng được lặp lại để dễ theo dõi. 1 = một bản ghi, 0..N = không hoặc nhiều bản ghi.')

panels=[
 ('01  Chủ nhà và tin', ('accounts','id (PK)'), ('listings','owner_id (FK)'), None),
 ('02  Lịch xem', ('accounts','id (PK)'), ('viewing_requests','tenant_id, listing_id (FK)'), ('listings','id (PK)')),
 ('03  Tin yêu thích', ('accounts','id (PK)'), ('favorites','account_id, listing_id (FK)'), ('listings','id (PK)')),
 ('04  Đánh giá', ('accounts','id (PK)'), ('reviews','author_id, listing_id (FK)'), ('listings','id (PK)')),
 ('05  Thông báo', ('accounts','id (PK)'), ('notifications','recipient_id (FK)'), None),
 ('06  Ảnh tin nhà', ('listings','id (PK)'), ('listing_photos','listing_id (FK)'), None),
 ('07  Tiện nghi', ('listings','id (PK)'), ('listing_amenities','listing_id, amenity_id (PK, FK)'), ('amenities','id (PK)')),
 ('08  Nhật ký thao tác', None, ('audit_events','actor, resource_type, resource_id'), None),
]
left=35; gap=18; panelW=(W-70-gap)/2; panelH=155; top=H-90
boxGap=36; boxW=(panelW-24-2*boxGap)/3; boxH=62
def entity(x,y,content,emphasized=False):
    name,fields=content
    c.setFillColor(green if emphasized else ink); c.roundRect(x,y,boxW,boxH,6,fill=1,stroke=0)
    c.setFillColor(white); c.setFont('ArialVNBold',10.5); c.drawCentredString(x+boxW/2,y+39,name)
    c.setFont('ArialVN',8.1); c.drawCentredString(x+boxW/2,y+20,fields)

for i,(title,a,b,d) in enumerate(panels):
    px=left+(i%2)*(panelW+gap); py=top-(i//2+1)*panelH
    c.setFillColor(panel); c.setStrokeColor(HexColor('#D5E2D8')); c.roundRect(px,py,panelW,panelH-10,8,fill=1,stroke=1)
    c.setFillColor(ink); c.setFont('ArialVNBold',12); c.drawString(px+13,py+panelH-32,title)
    y=py+37; x1=px+12; x2=x1+boxW+boxGap; x3=x2+boxW+boxGap
    if a: entity(x1,y,a)
    entity(x2,y,b,True)
    if d: entity(x3,y,d)
    c.setStrokeColor(green); c.setLineWidth(1.4); c.setFont('ArialVNBold',8.5); c.setFillColor(green)
    if a:
        c.line(x1+boxW,y+boxH/2,x2,y+boxH/2)
        c.drawCentredString(x1+boxW+7,y+boxH/2+7,'1')
        c.drawCentredString(x2-11,y+boxH/2-13,'0..N')
    if d:
        c.line(x2+boxW,y+boxH/2,x3,y+boxH/2)
        c.drawCentredString(x2+boxW+11,y+boxH/2-13,'0..N')
        c.drawCentredString(x3-7,y+boxH/2+7,'1')
    c.setFillColor(muted); c.setFont('ArialVN',8.3)
    if title.startswith('03'): c.drawString(px+13,py+15,'Một cặp tài khoản - tin chỉ có một bản ghi yêu thích.')
    elif title.startswith('04'): c.drawString(px+13,py+15,'Một tác giả chỉ có một đánh giá cho mỗi tin.')
    elif title.startswith('07'): c.drawString(px+13,py+15,'Bảng nối có khóa chính ghép từ hai khóa ngoại.')
    elif title.startswith('08'): c.drawString(px+13,py+15,'Nhật ký lưu actor và đối tượng dạng văn bản / ID, không khai báo FK.')
    elif title.startswith('02'): c.drawString(px+13,py+15,'tenant_id là người thuê; listing_id là tin được yêu cầu xem.')
    else: c.drawString(px+13,py+15,'Khóa ngoại ở bảng giữa trỏ đến khóa chính của bảng bên cạnh.')

c.setFont('ArialVN',8.6); c.setFillColor(muted)
c.drawString(35,24,'PK = khóa chính   ·   FK = khóa ngoại   ·   Chi tiết đầy đủ 10 bảng và 57 cột: docs/So-do-va-thiet-ke.md và database/schema.sql')
c.drawRightString(W-35,24,'Bản làm việc  /  12-2026')
c.showPage(); c.save()
print(DEST)
