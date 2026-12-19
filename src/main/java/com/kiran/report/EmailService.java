package com.kiran.report;

import jakarta.mail.internet.MimeMessage;
import java.util.Map;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

@Service
public class EmailService {
    private final ObjectProvider<JavaMailSender> mailSender;
    private final SpringTemplateEngine templates;
    private final ReportProperties props;

    public EmailService(ObjectProvider<JavaMailSender> mailSender, SpringTemplateEngine templates, ReportProperties props) {
        this.mailSender = mailSender; this.templates = templates; this.props = props;
    }

    /** Renders templates/email/report-email.html and sends it with the CSV and text report attached. */
    public void send(GeneratedReport r) throws Exception {
        JavaMailSender sender = mailSender.getIfAvailable();
        if (sender == null) throw new ReportException("Mail is not configured: set spring.mail.host");
        if (props.getEmail().getRecipients().isEmpty()) throw new ReportException("No recipients configured");

        Context ctx = new Context();
        ctx.setVariables(Map.of("from", r.from(), "to", r.to(), "count", r.count(), "total", r.total()));
        String html = templates.process("email/report-email", ctx);

        MimeMessage msg = sender.createMimeMessage();
        MimeMessageHelper h = new MimeMessageHelper(msg, true, "UTF-8");
        h.setFrom(props.getEmail().getFrom());
        h.setTo(props.getEmail().getRecipients().toArray(String[]::new));
        h.setSubject("Transaction report " + r.from() + " to " + r.to());
        h.setText(html, true);
        h.addAttachment(r.csv().getFileName().toString(), new FileSystemResource(r.csv()));
        h.addAttachment(r.txt().getFileName().toString(), new FileSystemResource(r.txt()));
        sender.send(msg);
    }
}
