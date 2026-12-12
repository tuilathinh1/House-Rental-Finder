package com.university.houserental.controller.api;

import com.university.houserental.dto.*;
import com.university.houserental.entity.*;
import com.university.houserental.service.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1")
public class AppApiController {
    private final AccountService accounts;
    private final ListingService listings;
    private final ListingPhotoService photos;
    private final ViewingService viewings;
    private final FavoriteService favorites;
    private final ReviewService reviews;
    private final NotificationService notifications;
    private final DashboardService dashboard;
    private final AuditService audit;
    public AppApiController(AccountService accounts, ListingService listings, ListingPhotoService photos,
                            ViewingService viewings, FavoriteService favorites, ReviewService reviews,
                            NotificationService notifications, DashboardService dashboard, AuditService audit) {
        this.accounts=accounts; this.listings=listings; this.photos=photos; this.viewings=viewings;
        this.favorites=favorites; this.reviews=reviews; this.notifications=notifications;
        this.dashboard=dashboard; this.audit=audit;
    }
    public record User(Long id, String name, String email, String phone, String role, boolean enabled) {
        static User from(Account a) { return new User(a.getId(),a.getName(),a.getEmail(),a.getPhone(),a.getRole(),a.isEnabled()); }
    }
    public record Card(Long id, String title, String district, String address, java.math.BigDecimal monthlyRent,
                       int bedrooms, int area, String status, String category, Long photoId) {
        static Card of(Listing l, Long photo) { return new Card(l.getId(),l.getTitle(),l.getDistrict(),l.getAddress(),
                l.getMonthlyRent(),l.getBedrooms(),l.getArea(),l.getStatus(),l.getCategory(),photo); }
    }
    public record Viewing(Long id, Long listingId, String title, String tenant, LocalDateTime requestedAt,
                          String status, String message) {
        static Viewing from(ViewingRequest v) { return new Viewing(v.getId(),v.getListing().getId(),v.getListing().getTitle(),
                v.getTenant().getName(),v.getRequestedAt(),v.getStatus(),v.getMessage()); }
    }
    public record ReviewItem(Long id, String author, int rating, String comment, Integer cleanliness, Integer accuracy, LocalDateTime createdAt, boolean mine) {
        static ReviewItem from(Review r, String email) { return new ReviewItem(r.getId(),r.getAuthor().getName(),r.getRating(),r.getComment(),r.getCleanliness(),r.getAccuracy(),r.getCreatedAt(),email!=null && r.getAuthor().getEmail().equalsIgnoreCase(email)); }
    }
    public record ProfileUpdate(String name, String phone) {}
    public record PasswordUpdate(String currentPassword, String newPassword, String confirmPassword) {}
    public record ViewingInput(Long listingId, LocalDateTime requestedAt, String message) {}
    public record ViewingChange(LocalDateTime requestedAt, String message) {}
    public record ResponseInput(String status) {}
    public record AccessInput(String role, boolean enabled) {}

    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    public void register(@Valid @RequestBody RegistrationForm form) {
        if (!form.getPassword().equals(form.getConfirmPassword())) throw new IllegalArgumentException("Mật khẩu xác nhận không khớp");
        accounts.register(form);
    }
    @GetMapping("/session") public User session(Principal p) { return User.from(accounts.profile(p.getName())); }
    @GetMapping("/listing-cards") @Transactional(readOnly=true)
    public PageResponse<Card> search(@RequestParam(required=false) String keyword, @RequestParam(required=false) String district,
            @RequestParam(required=false) String province, @RequestParam(required=false) String ward,
            @RequestParam(required=false) String category, @RequestParam(required=false) java.math.BigDecimal minRent,
            @RequestParam(required=false) java.math.BigDecimal maxRent, @RequestParam(required=false) Integer minBedrooms,
            @RequestParam(required=false) Integer minArea, @RequestParam(required=false) Long amenityId,
            @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="10") int size,
            @RequestParam(defaultValue="newest") String order, @RequestParam(defaultValue="none") String secondary) {
        Pagination.requireValidPage(page);
        if (!List.of(10,20,50,100).contains(size)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Số tin mỗi trang không hợp lệ");
        var result=listings.search(keyword,district,province,ward,category,minRent,maxRent,minBedrooms,minArea,amenityId,
                PageRequest.of(page,size,ListingSort.of(order,secondary)));
        var ids=photos.firstPhotos(result.getContent().stream().map(Listing::getId).toList());
        return PageResponse.from(result.map(l->Card.of(l,ids.get(l.getId()))));
    }
    @PutMapping("/profile") public User profile(@RequestBody ProfileUpdate input, Principal p) {
        accounts.updateProfile(p.getName(), input.name(), input.phone()); return User.from(accounts.profile(p.getName()));
    }
    @PutMapping("/profile/password") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void password(@RequestBody PasswordUpdate input, Principal p, HttpServletRequest request) {
        if (input.newPassword()==null || !input.newPassword().equals(input.confirmPassword())) throw new IllegalArgumentException("Mật khẩu xác nhận không khớp");
        accounts.changePassword(p.getName(),input.currentPassword(),input.newPassword());
        SecurityContextHolder.clearContext(); if (request.getSession(false)!=null) request.getSession(false).invalidate();
    }
    @GetMapping("/my-listings") @Transactional(readOnly=true)
    public PageResponse<Card> mine(@RequestParam(required=false) String keyword, @RequestParam(required=false) String district,
            @RequestParam(required=false) String status, @RequestParam(required=false) java.math.BigDecimal minRent,
            @RequestParam(required=false) java.math.BigDecimal maxRent, @RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="10") int size, @RequestParam(defaultValue="newest") String order,
            @RequestParam(defaultValue="none") String secondary, Principal p) {
        Pagination.requireValidPage(page);
        if (!List.of(10,20,50,100).contains(size)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Số tin mỗi trang không hợp lệ");
        var rows=listings.searchOwned(p.getName(),keyword,district,status,minRent,maxRent,PageRequest.of(page,size,ListingSort.of(order,secondary)));
        Map<Long,Long> ids=photos.firstPhotos(rows.getContent().stream().map(Listing::getId).toList());
        return PageResponse.from(rows.map(l -> Card.of(l,ids.get(l.getId()))));
    }
    @GetMapping("/my-listings/{id}") public ListingForm edit(@PathVariable Long id, Principal p) { return listings.editForm(id,p.getName()); }
    @GetMapping("/my-listings/{id}/photos") public List<Long> myPhotos(@PathVariable Long id, Principal p) {
        listings.editForm(id,p.getName()); return photos.photoIds(id);
    }
    @PostMapping("/my-listings/{id}/photos") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void upload(@PathVariable Long id,@RequestParam MultipartFile file,Principal p) { photos.upload(id,p.getName(),file); }
    @DeleteMapping("/my-listings/{id}/photos/{photo}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePhoto(@PathVariable Long id,@PathVariable Long photo,Principal p) { photos.delete(id,photo,p.getName()); }
    @GetMapping("/listings/{id}/photos") public List<Long> publicPhotos(@PathVariable Long id) {
        listings.publicDetails(id); return photos.photoIds(id);
    }
    @GetMapping("/favorites") @Transactional(readOnly=true)
    public List<Card> favorites(Principal p) {
        var rows=favorites.mine(p.getName()); var ids=photos.firstPhotos(rows.stream().map(f->f.getListing().getId()).toList());
        return rows.stream().map(f->Card.of(f.getListing(),ids.get(f.getListing().getId()))).toList();
    }
    @PostMapping("/favorites/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void favorite(@PathVariable Long id,Principal p){favorites.add(id,p.getName());}
    @DeleteMapping("/favorites/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void unfavorite(@PathVariable Long id,Principal p){favorites.remove(id,p.getName());}
    @GetMapping("/viewings/mine") @Transactional(readOnly=true) public PageResponse<Viewing> myViewings(@ModelAttribute ViewingSearchForm filter,Principal p){return PageResponse.from(viewings.search(p.getName(),false,filter).map(Viewing::from));}
    @GetMapping("/viewings/received") @Transactional(readOnly=true) public PageResponse<Viewing> received(@ModelAttribute ViewingSearchForm filter,Principal p){return PageResponse.from(viewings.search(p.getName(),true,filter).map(Viewing::from));}
    @PostMapping("/viewings") @ResponseStatus(HttpStatus.CREATED) public void request(@RequestBody ViewingInput v,Principal p){viewings.request(v.listingId(),p.getName(),v.requestedAt(),v.message());}
    @PutMapping("/viewings/{id}/edit") @ResponseStatus(HttpStatus.NO_CONTENT) public void revise(@PathVariable Long id,@RequestBody ViewingChange v,Principal p){viewings.revise(id,p.getName(),v.requestedAt(),v.message());}
    @PostMapping("/viewings/{id}/cancel") @ResponseStatus(HttpStatus.NO_CONTENT) public void cancel(@PathVariable Long id,Principal p){viewings.cancel(id,p.getName());}
    @PostMapping("/viewings/{id}/respond") @ResponseStatus(HttpStatus.NO_CONTENT) public void respond(@PathVariable Long id,@RequestBody ResponseInput input,Principal p){viewings.respond(id,p.getName(),input.status());}
    @GetMapping("/listings/{id}/reviews") @Transactional(readOnly=true) public PageResponse<ReviewItem> reviews(@PathVariable Long id, @ModelAttribute ReviewSearchForm filter, Principal p){return PageResponse.from(reviews.search(id,filter).map(r->ReviewItem.from(r,p==null?null:p.getName())));}
    @PostMapping("/listings/{id}/reviews") @ResponseStatus(HttpStatus.CREATED) public void review(@PathVariable Long id,@Valid @RequestBody ReviewForm f,Principal p){reviews.create(id,p.getName(),f.getRating(),f.getComment(),f.getCleanliness(),f.getAccuracy());}
    @PutMapping("/listings/{id}/reviews/{reviewId}") @ResponseStatus(HttpStatus.NO_CONTENT) public void updateReview(@PathVariable Long id,@PathVariable Long reviewId,@Valid @RequestBody ReviewForm f,Principal p){reviews.update(id,reviewId,p.getName(),f.getRating(),f.getComment(),f.getCleanliness(),f.getAccuracy());}
    @DeleteMapping("/listings/{id}/reviews/{reviewId}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteReview(@PathVariable Long id,@PathVariable Long reviewId,Principal p){reviews.delete(id,reviewId,p.getName());}
    @GetMapping("/notifications") public PageResponse<Notification> notifications(@RequestParam(defaultValue="0") int page,Principal p){return PageResponse.from(notifications.mine(p.getName(),page));}
    @PostMapping("/notifications/{id}/read") @ResponseStatus(HttpStatus.NO_CONTENT) public void read(@PathVariable Long id,Principal p){notifications.markRead(id,p.getName());}
    @PostMapping("/notifications/{id}/unread") @ResponseStatus(HttpStatus.NO_CONTENT) public void unread(@PathVariable Long id,Principal p){notifications.markUnread(id,p.getName());}
    @GetMapping("/admin/listings") @Transactional(readOnly=true) public List<Card> pending(){
        var rows=listings.pendingListings(); var ids=photos.firstPhotos(rows.stream().map(Listing::getId).toList());
        return rows.stream().map(l->Card.of(l,ids.get(l.getId()))).toList();
    }
    @GetMapping("/admin/dashboard") public DashboardStats dashboard(){return dashboard.stats();}
    @GetMapping("/admin/audit") public PageResponse<AuditEvent> audit(@RequestParam(defaultValue="0") int page){return PageResponse.from(audit.recent(page));}
    @PostMapping("/admin/listings/{id}/{decision}") @ResponseStatus(HttpStatus.NO_CONTENT) public void moderate(@PathVariable Long id,@PathVariable String decision,Principal p){
        if (!List.of("approve","reject").contains(decision)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Thao tác không hợp lệ");
        listings.moderate(id,decision.equals("approve"),p.getName());
    }
    @GetMapping("/admin/accounts") public PageResponse<User> users(@RequestParam(required=false) String name,
            @RequestParam(required=false) String email,@RequestParam(required=false) String phone,
            @RequestParam(required=false) String role,@RequestParam(required=false) Boolean enabled,
            @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size,
            @RequestParam(defaultValue="nameAsc") String order,@RequestParam(defaultValue="none") String secondary){
        Pagination.requireValidPage(page);
        if(!List.of(10,20,50,100).contains(size) || (role!=null && !role.isBlank() && !List.of("TENANT","LANDLORD","ADMIN").contains(role))) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Bộ lọc không hợp lệ");
        var sort=switch(order){case "nameAsc" -> org.springframework.data.domain.Sort.by("name").ascending();case "nameDesc" -> org.springframework.data.domain.Sort.by("name").descending();case "emailAsc" -> org.springframework.data.domain.Sort.by("email").ascending();case "newest" -> org.springframework.data.domain.Sort.by("id").descending();default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Sắp xếp không hợp lệ");};
        var extra=switch(secondary){case "none" -> org.springframework.data.domain.Sort.unsorted();case "roleAsc" -> org.springframework.data.domain.Sort.by("role").ascending();case "enabledFirst" -> org.springframework.data.domain.Sort.by("enabled").descending();case "emailAsc" -> org.springframework.data.domain.Sort.by("email").ascending();default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Sắp xếp phụ không hợp lệ");};
        for (var item:extra) if(sort.getOrderFor(item.getProperty())==null) sort=sort.and(org.springframework.data.domain.Sort.by(item));
        if(sort.getOrderFor("id")==null) sort=sort.and(org.springframework.data.domain.Sort.by("id"));
        return PageResponse.from(accounts.searchAccounts(name,email,phone,role,enabled,PageRequest.of(page,size,sort)).map(User::from));
    }
    @PostMapping("/admin/accounts") @ResponseStatus(HttpStatus.CREATED) public void createUser(@Valid @RequestBody AdminAccountForm form,Principal p){accounts.createByAdmin(form,p.getName());}
    @PutMapping("/admin/accounts/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void access(@PathVariable Long id,@RequestBody AccessInput input,Principal p){accounts.updateAccess(id,input.role(),input.enabled(),p.getName());}
    @PutMapping("/admin/accounts/{id}/profile") @ResponseStatus(HttpStatus.NO_CONTENT) public void editUser(@PathVariable Long id,@RequestBody ProfileUpdate input,Principal p){accounts.updateProfileByAdmin(id,input.name(),input.phone(),p.getName());}
}
