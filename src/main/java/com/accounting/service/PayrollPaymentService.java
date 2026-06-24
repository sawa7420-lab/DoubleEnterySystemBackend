// package com.accounting.service;

// import com.accounting.dto.PayrollPaymentRequest;
// import com.accounting.model.*;
// import com.accounting.repository.*;
// import org.springframework.stereotype.Service;
// import org.springframework.transaction.annotation.Transactional;

// import java.math.BigDecimal;
// import java.util.ArrayList;
// import java.util.List;

// @Service
// public class PayrollPaymentService {

//     private final PayrollRepository payrollRepository;
//     private final PayrollPaymentRepository paymentRepository;
//     private final PayrollDetailRepository detailRepository;
//     private final AccountRepository accountRepository;
//     private final TransactionRepository transactionRepository;
//     private final TransactionEntryRepository entryRepository;

//     public PayrollPaymentService(PayrollRepository payrollRepository,
//                                  PayrollPaymentRepository paymentRepository,
//                                  PayrollDetailRepository detailRepository,
//                                  AccountRepository accountRepository,
//                                  TransactionRepository transactionRepository,
//                                  TransactionEntryRepository entryRepository) {
//         this.payrollRepository  = payrollRepository;
//         this.paymentRepository  = paymentRepository;
//         this.detailRepository   = detailRepository;
//         this.accountRepository  = accountRepository;
//         this.transactionRepository = transactionRepository;
//         this.entryRepository    = entryRepository;
//     }

//     public List<PayrollPayment> getByPayroll(Long payrollId) {
//         return paymentRepository.findByPayrollId(payrollId);
//     }

//     public List<PayrollPayment> getByEmployee(Long employeeId) {
//         return paymentRepository.findByEmployeeIdOrderByPaymentDateDesc(employeeId);
//     }

//     /**
//      * Pay one or all employees in a payroll.
//      * For each payment:
//      *   DR  Salary Expense (EXPENSE account named "Salary Expense" for the company)
//      *   CR  Payment Account (Bank / Cash selected by user)
//      */
//     @Transactional
//     public List<PayrollPayment> processPayment(PayrollPaymentRequest req) {
//         Payroll payroll = payrollRepository.findById(req.getPayrollId())
//                 .orElseThrow(() -> new RuntimeException("Payroll not found"));

//         if (payroll.getStatus() != PayrollStatus.APPROVED && payroll.getStatus() != PayrollStatus.GENERATED) {
//             throw new RuntimeException("Payroll must be GENERATED or APPROVED before payment");
//         }

//         Account paymentAccount = accountRepository.findById(req.getPaymentAccountId())
//                 .orElseThrow(() -> new RuntimeException("Payment account not found"));

//         List<PayrollDetail> targets;
//         if (req.getEmployeeIds() != null && !req.getEmployeeIds().isEmpty()) {
//             targets = new ArrayList<>();
//             for (Long empId : req.getEmployeeIds()) {
//                 detailRepository.findByPayrollIdAndEmployeeId(payroll.getId(), empId)
//                         .ifPresent(targets::add);
//             }
//         } else {
//             targets = detailRepository.findByPayrollId(payroll.getId());
//         }

//         // Find or create the Salary Expense account for this company
//         Account salaryExpenseAccount = getOrCreateSalaryExpenseAccount(payroll.getCompany());

//         List<PayrollPayment> payments = new ArrayList<>();

//         for (PayrollDetail detail : targets) {
//             if (detail.getPaymentStatus() == PaymentStatus.PAID) continue;

//             BigDecimal netSalary = detail.getNetSalary();
//             if (netSalary.compareTo(BigDecimal.ZERO) <= 0) continue;

//             // Create double-entry transaction
//             Transaction txn = new Transaction();
//             txn.setDate(req.getPaymentDate());
//             txn.setDescription("Salary payment — " + detail.getEmployee().getFullName()
//                     + " — " + payroll.getPayPeriod());
//             txn.setCompany(payroll.getCompany());
//             txn.setEntries(new ArrayList<>());
//             Transaction savedTxn = transactionRepository.save(txn);

//             // DR Salary Expense
//             TransactionEntry debit = new TransactionEntry();
//             debit.setTransaction(savedTxn);
//             debit.setAccount(salaryExpenseAccount);
//             debit.setDebit(netSalary);
//             debit.setCredit(BigDecimal.ZERO);
//             debit.setDescription("Salary — " + detail.getEmployee().getFullName());
//             entryRepository.save(debit);

//             // CR Payment Account
//             TransactionEntry credit = new TransactionEntry();
//             credit.setTransaction(savedTxn);
//             credit.setAccount(paymentAccount);
//             credit.setDebit(BigDecimal.ZERO);
//             credit.setCredit(netSalary);
//             credit.setDescription("Salary paid — " + detail.getEmployee().getFullName());
//             entryRepository.save(credit);

//             // Mark detail as paid
//             detail.setPaymentStatus(PaymentStatus.PAID);
//             detailRepository.save(detail);

//             // Record payment
//             PayrollPayment payment = new PayrollPayment();
//             payment.setPayroll(payroll);
//             payment.setEmployee(detail.getEmployee());
//             payment.setAmountPaid(netSalary);
//             payment.setPaymentDate(req.getPaymentDate());
//             payment.setPaymentAccount(paymentAccount);
//             payment.setLinkedTransaction(savedTxn);
//             payment.setStatus(PaymentStatus.PAID);
//             payment.setNotes(req.getNotes());
//             payments.add(paymentRepository.save(payment));
//         }

//         // If all details are paid, mark the payroll as PAID
//         long unpaidCount = detailRepository.findByPayrollId(payroll.getId()).stream()
//                 .filter(d -> d.getPaymentStatus() != PaymentStatus.PAID)
//                 .count();
//         if (unpaidCount == 0) {
//             payroll.setStatus(PayrollStatus.PAID);
//             payrollRepository.save(payroll);
//         }

//         return payments;
//     }

//     // ── helpers ───────────────────────────────────────────────────────────────

//     private Account getOrCreateSalaryExpenseAccount(Company company) {
//         return accountRepository
//                 .findByNameAndCompanyId("Salary Expense", company.getId())
//                 .orElseGet(() -> {
//                     Account acc = new Account();
//                     acc.setName("Salary Expense");
//                     acc.setType(Account.AccountType.EXPENSE);
//                     acc.setCompany(company);
//                     return accountRepository.save(acc);
//                 });
//     }
// }
package com.accounting.service;

import com.accounting.dto.PayrollPaymentRequest;
import com.accounting.model.*;
import com.accounting.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class PayrollPaymentService {

    private final PayrollRepository payrollRepository;
    private final PayrollPaymentRepository paymentRepository;
    private final PayrollDetailRepository detailRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionEntryRepository entryRepository;
    // ✅ Project Accounting: salary allocation hook
    private final ProjectSalaryAllocationService salaryAllocationService;

    public PayrollPaymentService(PayrollRepository payrollRepository,
                                 PayrollPaymentRepository paymentRepository,
                                 PayrollDetailRepository detailRepository,
                                 AccountRepository accountRepository,
                                 TransactionRepository transactionRepository,
                                 TransactionEntryRepository entryRepository,
                                 ProjectSalaryAllocationService salaryAllocationService) {
        this.payrollRepository  = payrollRepository;
        this.paymentRepository  = paymentRepository;
        this.detailRepository   = detailRepository;
        this.accountRepository  = accountRepository;
        this.transactionRepository = transactionRepository;
        this.entryRepository    = entryRepository;
        this.salaryAllocationService = salaryAllocationService;
    }

    public List<PayrollPayment> getByPayroll(Long payrollId) {
        return paymentRepository.findByPayrollId(payrollId);
    }

    public List<PayrollPayment> getByEmployee(Long employeeId) {
        return paymentRepository.findByEmployeeIdOrderByPaymentDateDesc(employeeId);
    }

    /**
     * Pay one or all employees in a payroll.
     * For each payment:
     *   DR  Salary Expense (EXPENSE account named "Salary Expense" for the company)
     *   CR  Payment Account (Bank / Cash selected by user)
     *
     * ✅ After each payment, if the employee has active ProjectStaff records,
     *    project-tagged TransactionEntry records are created and
     *    ProjectSalaryAllocation records are saved.
     */
    @Transactional
    public List<PayrollPayment> processPayment(PayrollPaymentRequest req) {
        Payroll payroll = payrollRepository.findById(req.getPayrollId())
                .orElseThrow(() -> new RuntimeException("Payroll not found"));

        if (payroll.getStatus() != PayrollStatus.APPROVED && payroll.getStatus() != PayrollStatus.GENERATED) {
            throw new RuntimeException("Payroll must be GENERATED or APPROVED before payment");
        }

        Account paymentAccount = accountRepository.findById(req.getPaymentAccountId())
                .orElseThrow(() -> new RuntimeException("Payment account not found"));

        List<PayrollDetail> targets;
        if (req.getEmployeeIds() != null && !req.getEmployeeIds().isEmpty()) {
            targets = new ArrayList<>();
            for (Long empId : req.getEmployeeIds()) {
                detailRepository.findByPayrollIdAndEmployeeId(payroll.getId(), empId)
                        .ifPresent(targets::add);
            }
        } else {
            targets = detailRepository.findByPayrollId(payroll.getId());
        }

        // Find or create the Salary Expense account for this company
        Account salaryExpenseAccount = getOrCreateSalaryExpenseAccount(payroll.getCompany());

        List<PayrollPayment> payments = new ArrayList<>();

        for (PayrollDetail detail : targets) {
            if (detail.getPaymentStatus() == PaymentStatus.PAID) continue;

            BigDecimal netSalary = detail.getNetSalary();
            if (netSalary.compareTo(BigDecimal.ZERO) <= 0) continue;

            // Create double-entry transaction
            Transaction txn = new Transaction();
            txn.setDate(req.getPaymentDate());
            txn.setDescription("Salary payment — " + detail.getEmployee().getFullName()
                    + " — " + payroll.getPayPeriod());
            txn.setCompany(payroll.getCompany());
            txn.setEntries(new ArrayList<>());
            Transaction savedTxn = transactionRepository.save(txn);

            // DR Salary Expense
            TransactionEntry debit = new TransactionEntry();
            debit.setTransaction(savedTxn);
            debit.setAccount(salaryExpenseAccount);
            debit.setDebit(netSalary);
            debit.setCredit(BigDecimal.ZERO);
            debit.setDescription("Salary — " + detail.getEmployee().getFullName());
            entryRepository.save(debit);

            // CR Payment Account
            TransactionEntry credit = new TransactionEntry();
            credit.setTransaction(savedTxn);
            credit.setAccount(paymentAccount);
            credit.setDebit(BigDecimal.ZERO);
            credit.setCredit(netSalary);
            credit.setDescription("Salary paid — " + detail.getEmployee().getFullName());
            entryRepository.save(credit);

            // Mark detail as paid
            detail.setPaymentStatus(PaymentStatus.PAID);
            detailRepository.save(detail);

            // Record payment
            PayrollPayment payment = new PayrollPayment();
            payment.setPayroll(payroll);
            payment.setEmployee(detail.getEmployee());
            payment.setAmountPaid(netSalary);
            payment.setPaymentDate(req.getPaymentDate());
            payment.setPaymentAccount(paymentAccount);
            payment.setLinkedTransaction(savedTxn);
            payment.setStatus(PaymentStatus.PAID);
            payment.setNotes(req.getNotes());
            payments.add(paymentRepository.save(payment));

            // ✅ Project Accounting: auto-allocate salary to projects
            // Link the saved transaction back to the payroll for the allocation service
            payroll.setLinkedTransaction(savedTxn);
            salaryAllocationService.allocateForPayrollDetail(
                    detail, salaryExpenseAccount, req.getPaymentDate());
        }

        // If all details are paid, mark the payroll as PAID
        long unpaidCount = detailRepository.findByPayrollId(payroll.getId()).stream()
                .filter(d -> d.getPaymentStatus() != PaymentStatus.PAID)
                .count();
        if (unpaidCount == 0) {
            payroll.setStatus(PayrollStatus.PAID);
            payrollRepository.save(payroll);
        }

        return payments;
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private Account getOrCreateSalaryExpenseAccount(Company company) {
        return accountRepository
                .findByNameAndCompanyId("Salary Expense", company.getId())
                .orElseGet(() -> {
                    Account acc = new Account();
                    acc.setName("Salary Expense");
                    acc.setType(Account.AccountType.EXPENSE);
                    acc.setCompany(company);
                    return accountRepository.save(acc);
                });
    }
}
