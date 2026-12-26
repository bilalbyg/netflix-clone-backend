package com.netflixclone.identity.internal;

import java.time.Duration;
import java.util.Locale;
import java.util.ResourceBundle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.retry.RetryException;
import org.springframework.core.retry.RetryPolicy;
import org.springframework.core.retry.RetryTemplate;
import org.springframework.mail.MailSendException;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Sends mails after the commit and in another thread: a rolled back registration sends nothing, and a
 * slow mail server does not hold a database connection. After a short outage it tries again; when
 * that fails too, the user can request a new mail.
 */
@Component
class SendIdentityMail {

	private static final Logger log = LoggerFactory.getLogger(SendIdentityMail.class);

	private final MailSender mailSender;
	private final String from;
	private final String webUrl;
	private final RetryTemplate retry;

	@Autowired
	SendIdentityMail(MailSender mailSender, IdentityProperties properties) {
		this(mailSender, properties.mailFrom(), properties.webUrl(), Duration.ofSeconds(3));
	}

	SendIdentityMail(MailSender mailSender, String from, String webUrl, Duration retryDelay) {
		this.mailSender = mailSender;
		this.from = from;
		this.webUrl = webUrl;
		// Not for a wrong mail password: that needs a new setting, not another try.
		this.retry = new RetryTemplate(RetryPolicy.builder()
				.maxRetries(2).delay(retryDelay).includes(MailSendException.class).build());
	}

	@Async
	@TransactionalEventListener
	void send(IdentityMail mail) {
		ResourceBundle texts = ResourceBundle.getBundle("mail/identity", mail.locale(),
				ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES));
		String name = mail.kind().name().toLowerCase(Locale.ROOT);
		// After the #, because browsers do not send that part to servers, so the token stays out of their logs.
		String content = switch (mail.kind()) {
			case VERIFICATION_CODE -> mail.secret();
			case PASSWORD_RESET -> webUrl + "/reset-password#token=" + mail.secret();
		};

		SimpleMailMessage message = new SimpleMailMessage();
		message.setFrom(from);
		message.setTo(mail.email());
		message.setSubject(texts.getString(name + ".subject"));
		message.setText(texts.getString(name + ".text").replace("{content}", content));
		try {
			retry.execute(() -> {
				mailSender.send(message);
				return null;
			});
		}
		catch (RetryException e) {
			// The type only: the message of the exception can contain the address of the user.
			log.error("Could not send a {} mail: {}. Check the MAIL_ settings.", mail.kind(), e.getCause().getClass().getSimpleName());
		}
	}
}
