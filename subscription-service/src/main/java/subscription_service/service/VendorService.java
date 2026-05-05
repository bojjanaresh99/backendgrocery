package subscription_service.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import subscription_service.dto.CredentialResponse;
import subscription_service.entity.*;
import subscription_service.repository.*;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class VendorService {

    @Autowired
    private VendorEnquiryRepository enquiryRepo;   // ✅ Must be autowired

    @Autowired
    private VendorRepository vendorRepo;            // ✅ Must be autowired

    @Autowired
    private PlanRepository planRepo;

    @Autowired
    private SubscriptionRepository subscriptionRepo;

    @Autowired
    private VendorCredentialRepository credentialRepo;

    // ✅ Step 1 — Create Enquiry
    public VendorEnquiry createEnquiry(VendorEnquiry req) {
        req.setStatus("PENDING");
        return enquiryRepo.save(req);
    }

    // ✅ Step 2 — Admin Approves Vendor
   public Vendor approveVendor(Long enquiryId) {

    VendorEnquiry enquiry = enquiryRepo.findById(enquiryId)
            .orElseThrow(() -> new RuntimeException("Enquiry not found with id: " + enquiryId));

    enquiry.setStatus("APPROVED");
    enquiryRepo.save(enquiry);

    Vendor vendor = new Vendor();
    vendor.setCompanyName(enquiry.getCompanyName());
    vendor.setEmail(enquiry.getEmail());
    vendor.setMobile(enquiry.getMobile());
    vendor.setName(enquiry.getName());
    vendor.setStatus("APPROVED");
    vendor.setIsActive(true);   // ✅ Set is_active = true on approval

    return vendorRepo.save(vendor);
}

    // ✅ Step 3 — Vendor Selects Plan
    public String purchaseSubscription(Long vendorId, Long planId) {

        Vendor vendor = vendorRepo.findById(vendorId)
                .orElseThrow(() -> new RuntimeException("Vendor not found with id: " + vendorId));

        if (!"APPROVED".equals(vendor.getStatus())) {
            throw new RuntimeException("Vendor is not approved yet ❌");
        }

        planRepo.findById(planId)
                .orElseThrow(() -> new RuntimeException("Plan not found with id: " + planId));

        Subscription existing = subscriptionRepo.findTopByUserIdOrderByIdDesc(vendorId);
        if (existing != null &&
                existing.getExpiryDate() != null &&
                existing.getExpiryDate().isAfter(LocalDate.now())) {
            throw new RuntimeException("Vendor already has an active subscription ❌");
        }

        return "Plan selected ✅. Proceed to payment for vendorId: "
                + vendorId + ", planId: " + planId;
    }

    // ✅ Step 4 — Payment → Create Subscription → Generate Credentials
    public CredentialResponse processPayment(Long vendorId, Long planId) {

        // 🔍 Fetch Vendor
        Vendor vendor = vendorRepo.findById(vendorId)
                .orElseThrow(() -> new RuntimeException("Vendor not found with id: " + vendorId));

        // 🔍 Fetch Plan
        Plan plan = planRepo.findById(planId)
                .orElseThrow(() -> new RuntimeException("Plan not found with id: " + planId));

        // 🧱 Create Subscription
        Subscription sub = new Subscription();
        sub.setUserId(vendorId);
        sub.setPlan(plan);
        sub.setStartDate(LocalDate.now());

        switch (plan.getPlanType()) {
            case MONTHLY:
                sub.setExpiryDate(LocalDate.now().plusMonths(1));
                break;
            case YEARLY:
                sub.setExpiryDate(LocalDate.now().plusYears(1));
                break;
            default:
                throw new RuntimeException("Invalid PlanType ❌");
        }

        sub.setStatus("ACTIVE");
        Subscription savedSub = subscriptionRepo.save(sub);

        // ✅ Activate vendor
        vendor.setStatus("ACTIVE");
        vendorRepo.save(vendor);

        // ✅ Generate Credentials from Company Name
        String companySlug = vendor.getCompanyName()
                .toLowerCase()
                .replaceAll("\\s+", "");             // "Tech Corp" → "techcorp"

        String username = companySlug + "@vendor.com";
        String password = companySlug + "@"
                + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        // 💾 Save Credentials
        VendorCredential credential = new VendorCredential();
        credential.setVendorId(vendorId);
        credential.setUsername(username);
        credential.setPassword(password);
        credential.setSubscriptionId(savedSub.getId());
        credentialRepo.save(credential);

        return new CredentialResponse(
                "Payment successful! Your credentials are ready ✅",
                username,
                password,
                plan.getName(),
                sub.getExpiryDate().toString()
        );
    }

    // ✅ Manual Activate
    public String activateVendor(Long vendorId) {
        Vendor vendor = vendorRepo.findById(vendorId)
                .orElseThrow(() -> new RuntimeException("Vendor not found with id: " + vendorId));
        vendor.setStatus("ACTIVE");
        vendor.setIsActive(true);   // ✅ Add this
        vendorRepo.save(vendor);
        return "Vendor activated ✅";
    }
}