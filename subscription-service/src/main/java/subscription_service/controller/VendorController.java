package subscription_service.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import subscription_service.dto.CredentialResponse;
import subscription_service.entity.Vendor;
import subscription_service.entity.VendorEnquiry;
import subscription_service.repository.VendorEnquiryRepository;
import subscription_service.service.VendorService;

@RestController
@RequestMapping("/api/vendors")
@CrossOrigin(origins = "*")
public class VendorController {

    @Autowired
    private VendorService service;

    @Autowired
    private VendorEnquiryRepository enquiryRepo;   // ✅ For debug endpoint

    // ✅ Step 1 — Submit Enquiry
    @PostMapping("/enquiry")
    public VendorEnquiry enquiry(@RequestBody VendorEnquiry req) {
        return service.createEnquiry(req);
    }

    // ✅ Debug — Check all enquiries in DB
    @GetMapping("/enquiry/all")
    public List<VendorEnquiry> getAllEnquiries() {
        return enquiryRepo.findAll();
    }

    // ✅ Step 2 — Admin Approves
    @PostMapping("/approve/{id}")
    public Vendor approve(@PathVariable Long id) {
        return service.approveVendor(id);
    }

    // ✅ Step 3 — Vendor Selects Plan
    @PostMapping("/subscribe/{vendorId}")
    public String subscribe(
            @PathVariable Long vendorId,
            @RequestParam Long planId) {
        return service.purchaseSubscription(vendorId, planId);
    }

    // ✅ Step 4 — Payment → Returns Credentials
    @PostMapping("/payment/{vendorId}")
    public CredentialResponse payment(
            @PathVariable Long vendorId,
            @RequestParam Long planId) {
        return service.processPayment(vendorId, planId);
    }

    // ✅ Manual Activate
    @PostMapping("/activate/{vendorId}")
    public String activate(@PathVariable Long vendorId) {
        return service.activateVendor(vendorId);
    }
}