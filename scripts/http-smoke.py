import requests, re, os
from datetime import datetime, timedelta
from urllib.parse import urlparse
from PIL import Image
from io import BytesIO
base=os.environ.get('HRF_SMOKE_BASE','http://localhost:18080')
if urlparse(base).hostname not in ('localhost', '127.0.0.1', '::1'):
    raise SystemExit('Chỉ chạy bài kiểm tra này trên máy cục bộ với H2 mới và dữ liệu tạm.')
future=(datetime.now() + timedelta(days=7)).replace(hour=12, minute=0, second=0, microsecond=0)
def token(html):
    match = re.search(r'name="_csrf"\s+value="([^"]+)"', html)
    if not match:
        raise AssertionError('Missing CSRF token')
    return match.group(1)
def get(session, path):
    r=session.get(base+path)
    print("GET", path, "->", r.url)
    assert r.status_code == 200, (path,r.status_code,r.text[:500])
    return r
def post(session,path,data,source):
    data['_csrf']=token(get(session,source).text)
    r=session.post(base+path,data=data,allow_redirects=False)
    print("POST", path, r.status_code, r.headers.get("Location"))
    assert r.status_code in (302,303), (path,r.status_code,r.text[:800])
    return r
owner=requests.Session()
post(owner,'/register',dict(name='Owner',email='owner2@example.com',password='password123',confirmPassword='password123',role='LANDLORD'),'/register')
post(owner,'/login',dict(username='owner2@example.com',password='password123'),'/login')
post(owner,'/listings',dict(title='Test house',district='Thu Duc',address='1 Road',monthlyRent='4000000',bedrooms='1',area='25',description='A bright room',amenityIds='1'),'/listings/new')
r=get(owner,'/listings/mine')
assert 'Test house' in r.text
csv = get(owner,'/listings/export')
assert 'Test house' in csv.text and 'text/csv' in csv.headers['Content-Type']
assert get(owner,'/listings/1/edit').status_code==200
photo_page=get(owner,'/listings/1/photos')
picture=BytesIO()
Image.new('RGB',(5,5),'#65aabb').save(picture,'PNG')
response=owner.post(base+'/listings/1/photos',data={'_csrf':token(photo_page.text)},
                    files={'file':('demo.png',picture.getvalue(),'image/png')},allow_redirects=False)
assert response.status_code==302, (response.status_code,response.text[:300])
assert get(requests.Session(),'/photos/1').headers['Content-Type'].startswith('image/png')
photo_page=get(owner,'/listings/1/photos')
second=owner.post(base+'/listings/1/photos',data={'_csrf':token(photo_page.text)},
                  files={'file':('second.png',picture.getvalue(),'image/png')},allow_redirects=False)
assert second.status_code==302
detail=get(requests.Session(),'/listings/1')
assert 'Test house' in detail.text and '/photos/1' in detail.text and '/photos/2' in detail.text
photo_page=get(owner,'/listings/1/photos')
invalid_photo=owner.post(base+'/listings/1/photos',data={'_csrf':token(photo_page.text)},
                         files={'file':('fake.png',b'not an image','image/png')},allow_redirects=False)
assert invalid_photo.status_code==400 and 'Không đọc được ảnh' in invalid_photo.text
assert 'Vui lòng chọn lại ảnh' in invalid_photo.text and '/photos/1' in invalid_photo.text
tenant=requests.Session()
post(tenant,'/register',dict(name='Tenant',email='tenant2@example.com',password='password123',confirmPassword='password123',role='TENANT'),'/register')
post(tenant,'/login',dict(username='tenant2@example.com',password='password123'),'/login')
r=get(tenant,'/listings?district=Thu&maxRent=5000000')
assert 'Test house' in r.text
assert 'Test house' in get(tenant,'/listings?amenityId=1').text
assert 'Test house' not in get(tenant,'/listings?amenityId=2').text
api=get(tenant,'/api/v1/listings?keyword=Test&minRent=3000000&maxRent=5000000&minBedrooms=1&minArea=20&order=priceAsc').json()
assert api['totalElements']==1 and api['content'][0]['title']=='Test house'
post(tenant,'/favorites/1',{},'/listings')
assert 'Test house' in get(tenant,'/favorites').text
assert get(tenant,'/listings/1/reviews').status_code == 200
post(tenant,'/viewings',dict(listingId='1',requestedAt=future.isoformat(timespec='minutes'),message='Hello'),'/viewings/new?listingId=1')
edit=get(tenant,'/viewings/1/edit')
assert 'Hello' in edit.text
post(tenant,'/viewings/1/edit',dict(requestedAt=(future+timedelta(hours=2)).isoformat(timespec='minutes'),message='Updated request'),'/viewings/1/edit')
assert 'thông báo chưa đọc' in get(owner,'/').text
count=owner.get(base+'/notifications/unread-count')
assert count.status_code==200 and count.json()['count'] >= 1
assert 'no-store' in count.headers.get('Cache-Control','')
assert requests.get(base+'/notifications/unread-count',allow_redirects=False).status_code in (302,303)
notification_page=get(owner,'/notifications')
notification_match=re.search(r'action="/notifications/(\d+)/read"', notification_page.text)
assert notification_match, 'Không tìm thấy thông báo chưa đọc của chủ nhà'
notification_id=notification_match.group(1)
post(owner,f'/notifications/{notification_id}/read',{},'/notifications')
post(owner,f'/notifications/{notification_id}/unread',{},'/notifications')
r=get(owner,'/viewings/received')
assert 'Updated request' in r.text
assert 'kể cả cho các tin khác nhau, cần cách nhau ít nhất một giờ' in r.text
post(owner,'/viewings/1/response',dict(status='CONFIRMED'),'/viewings/received')
r=get(tenant,f'/viewings/mine?status=CONFIRMED&from={future.date()}&to={future.date()}')
assert 'Đã xác nhận' in r.text
review=tenant.post(base+'/listings/1/reviews',data={'_csrf':token(get(tenant,'/listings/1/reviews').text),'rating':'5','comment':'Good'},allow_redirects=False)
assert review.status_code==403, (review.status_code,review.text[:500])
assert 'Good' in review.text and 'Cần có lịch xem đã xác nhận' in review.text
assert tenant.get(base+'/listings/1/edit').status_code==403
assert tenant.get(base+'/listings/1/photos').status_code==403
assert tenant.get(base+'/listings/export').status_code==403
admin=requests.Session()
post(admin,'/login',dict(username='admin@example.com',password='example-password-123'),'/login')
assert get(admin,'/admin').status_code==200
assert get(admin,'/admin/audit').status_code==200
assert 'owner2@example.com' in get(admin,'/admin/accounts?email=owner2&role=LANDLORD&enabled=true').text
post(admin,'/admin/accounts/new',dict(name='Created Admin',email='admin2@example.com',password='password123',role='ADMIN'),'/admin/accounts/new')
assert 'admin2@example.com' in get(admin,'/admin/accounts?email=admin2').text
review_token=token(get(tenant,'/listings/1/reviews').text)
post(owner,'/listings/1/archive',{},'/listings/mine')
assert requests.get(base+'/listings/1/reviews').status_code==404
assert tenant.post(base+'/listings/1/reviews',data={'_csrf':review_token,'rating':'5','comment':'Later'}).status_code==404
assert requests.get(base+'/listings/1').status_code==404
assert requests.get(base+'/photos/1').status_code==404
print('Registration, login, listing, API filters, viewing edit, confirmation, review eligibility and admin checks passed')


