package com.hrm.payroll.service;

import com.hrm.payroll.entity.Payslip;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendPayslipEmail(Payslip payslip, byte[] pdfBytes) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setTo(payslip.getEmployee().getEmail());
        helper.setSubject("Payslip for " + payslip.getPayPeriodDisplay());
        helper.setText("Dear " + payslip.getEmployee().getFullName() + ",\n\n" +
                "Please find attached your payslip for the period " + payslip.getPayPeriodDisplay() + ".\n\n" +
                "Net Pay: " + payslip.getNetSalary() + "\n\n" +
                "Best regards,\n" +
                "HR Department\n" +
                "HRM Payroll System");

        helper.addAttachment("Payslip_" + payslip.getPayPeriodDisplay() + ".pdf", 
                new jakarta.mail.util.ByteArrayDataSource(pdfBytes, "application/pdf"));

        mailSender.send(message);
    }

    public void sendTestEmail(String toEmail) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setTo(toEmail);
        helper.setSubject("Test Email from HRM Payroll System");
        helper.setText("This is a test email from the HRM Payroll System.\n\n" +
                "If you receive this email, the email configuration is working correctly.");

        mailSender.send(message);
    }
}