package archfixture.violation;

import org.springframework.modulith.Modulith;

/**
 * Root of a tiny fake application used only to prove that module verification fails when it should.
 * It lives outside of com.netflixclone so the real module scan never sees it.
 * Module a reaches into the internal package of module b, which is forbidden.
 */
@Modulith
public class ViolationFixtureApplication {
}
