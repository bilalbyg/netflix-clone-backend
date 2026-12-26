package com.netflixclone;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;

/** Keeps the mails instead of sending them, so no test can reach a real mailbox. */
public class SentMails implements MailSender {

	private final List<SimpleMailMessage> mails = new CopyOnWriteArrayList<>();

	@Override
	public void send(SimpleMailMessage... messages) {
		mails.addAll(List.of(messages));
	}

	public List<SimpleMailMessage> to(String email) {
		return mails.stream().filter(mail -> List.of(mail.getTo()).contains(email)).toList();
	}

	/** Mails leave in another thread after the commit, so this waits until the given number has arrived. */
	public SimpleMailMessage waitForMail(String email, int number) {
		Instant end = Instant.now().plus(Duration.ofSeconds(10));
		while (to(email).size() < number) {
			assertThat(Instant.now()).as("mail %s to %s", number, email).isBefore(end);
			try {
				Thread.sleep(20);
			}
			catch (InterruptedException e) {
				throw new IllegalStateException(e);
			}
		}
		return to(email).get(number - 1);
	}

	public String waitForCode(String email, int number) {
		return find("\\b(\\d{6})\\b", waitForMail(email, number));
	}

	public String waitForResetToken(String email, int number) {
		return find("token=([\\w-]+)", waitForMail(email, number));
	}

	private static String find(String pattern, SimpleMailMessage mail) {
		Matcher matcher = Pattern.compile(pattern).matcher(mail.getText());
		assertThat(matcher.find()).as(mail.getText()).isTrue();
		return matcher.group(1);
	}
}
