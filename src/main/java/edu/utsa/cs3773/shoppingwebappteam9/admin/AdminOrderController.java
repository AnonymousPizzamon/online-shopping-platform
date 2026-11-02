package edu.utsa.cs3773.shoppingwebappteam9.admin;

import edu.utsa.cs3773.shoppingwebappteam9.domain.Order;
import edu.utsa.cs3773.shoppingwebappteam9.domain.OrderStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** The admin's Orders page: open and completed tabs, sortable (A6, A7). */
@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController {

    private final AdminOrderService adminOrderService;

    public AdminOrderController(AdminOrderService adminOrderService) {
        this.adminOrderService = adminOrderService;
    }

    @GetMapping
    public String orders(@RequestParam(defaultValue = "open") String status,
                         @RequestParam(defaultValue = "NEWEST") String sort,
                         Model model) {
        OrderStatus orderStatus = "completed".equalsIgnoreCase(status) ? OrderStatus.COMPLETED : OrderStatus.OPEN;
        AdminOrderService.OrderSort orderSort = AdminOrderService.OrderSort.fromRequest(sort);

        model.addAttribute("orders", adminOrderService.find(orderStatus, orderSort));
        model.addAttribute("status", orderStatus.name().toLowerCase());
        model.addAttribute("sort", orderSort.name());
        model.addAttribute("openCount", adminOrderService.count(OrderStatus.OPEN));
        model.addAttribute("completedCount", adminOrderService.count(OrderStatus.COMPLETED));
        return "admin/orders";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable long id,
                         @RequestParam(defaultValue = "NEWEST") String sort,
                         Model model) {
        model.addAttribute("order", adminOrderService.findDetailed(id));
        // Kept so "Back to orders" returns to the same tab and sort.
        model.addAttribute("sort", AdminOrderService.OrderSort.fromRequest(sort).name());
        return "admin/order-detail";
    }

    @PostMapping("/{id}/complete")
    public String complete(@PathVariable long id,
                           @RequestParam(defaultValue = "NEWEST") String sort,
                           @RequestParam(defaultValue = "list") String returnTo,
                           RedirectAttributes redirectAttributes) {
        Order order = adminOrderService.updateStatus(id, OrderStatus.COMPLETED);
        redirectAttributes.addFlashAttribute("successMessage", "Order " + order.getOrderNumber() + " marked as complete.");
        return redirectAfterStatusChange(id, "open", sort, returnTo);
    }

    @PostMapping("/{id}/reopen")
    public String reopen(@PathVariable long id,
                         @RequestParam(defaultValue = "NEWEST") String sort,
                         @RequestParam(defaultValue = "list") String returnTo,
                         RedirectAttributes redirectAttributes) {
        Order order = adminOrderService.updateStatus(id, OrderStatus.OPEN);
        redirectAttributes.addFlashAttribute("successMessage", "Order " + order.getOrderNumber() + " moved back to open.");
        return redirectAfterStatusChange(id, "completed", sort, returnTo);
    }

    /** Back to the details page if the button was pressed there, otherwise to the tab the order left. */
    private static String redirectAfterStatusChange(long id, String listStatus, String sort, String returnTo) {
        String sortName = AdminOrderService.OrderSort.fromRequest(sort).name();
        if ("detail".equals(returnTo)) {
            return "redirect:/admin/orders/" + id + "?sort=" + sortName;
        }
        return "redirect:/admin/orders?status=" + listStatus + "&sort=" + sortName;
    }
}
