package com.netflixclone.identity.internal;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.time.Duration;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;

class SendIdentityMailTest {

	private final MailSender server = mock();
	private final SendIdentityMail sendMail = new SendIdentityMail(server, "from@example.com",
			"http://localhost:5173", Duration.ofMillis(1));
	private final IdentityMail mail = new IdentityMail(IdentityMail.Kind.VERIFICATION_CODE, "ada@example.com",
			"123456", Locale.ENGLISH);

	@Test
	void should_try_again_after_a_short_outage() {
		willThrow(new MailSendException("down")).willDoNothing().given(server).send(any(SimpleMailMessage.class));
		sendMail.send(mail);
		verify(server, times(2)).send(any(SimpleMailMessage.class));
	}

	@Test
	void should_give_up_after_three_tries() {
		willThrow(new MailSendException("down")).given(server).send(any(SimpleMailMessage.class));
		assertThatCode(() -> sendMail.send(mail)).doesNotThrowAnyException();
		verify(server, times(3)).send(any(SimpleMailMessage.class));
	}

	@Test
	void should_not_repeat_a_wrong_mail_password() {
		willThrow(new MailAuthenticationException("wrong")).given(server).send(any(SimpleMailMessage.class));
		sendMail.send(mail);
		verify(server, times(1)).send(any(SimpleMailMessage.class));
	}
}
