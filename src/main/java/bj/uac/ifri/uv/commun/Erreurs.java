package bj.uac.ifri.uv.commun;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.Instant;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.ModelAndView;

/** Transforme chaque refus en page avec la cause et l'action possible (ENF-08). */
@ControllerAdvice
public class Erreurs {

	private final Clock horloge;

	public Erreurs(Clock horloge) {
		this.horloge = horloge;
	}

	@ModelAttribute("maintenant")
	Instant maintenant() {
		return horloge.instant();
	}

	/** Une variable et non un bean : Thymeleaf interdit les beans dans certains attributs. */
	@ModelAttribute("fr")
	Dates dates() {
		return new Dates();
	}

	@ExceptionHandler(RegleNonRespectee.class)
	ModelAndView regle(RegleNonRespectee refus) {
		return page(HttpStatus.CONFLICT, refus.cause(), refus.aide());
	}

	@ExceptionHandler(AccesRefuse.class)
	ModelAndView acces(AccesRefuse refus) {
		return page(HttpStatus.FORBIDDEN, refus.getMessage(), refus.aide());
	}

	@ExceptionHandler(Introuvable.class)
	ModelAndView introuvable() {
		return page(HttpStatus.NOT_FOUND, "Cette page n’existe pas", "Vérifiez l’adresse, ou revenez au catalogue.");
	}

	/** Une date écrite à la main, hors du calendrier : aucune page n'en produit. */
	@ExceptionHandler(DateTimeException.class)
	ModelAndView dateImpossible() {
		return page(HttpStatus.BAD_REQUEST, "Cette date n’est pas valable.", "Revenez à la page précédente et choisissez une autre date.");
	}

	/** Une contrainte d'unicité de la base a refusé l'écriture. Hors d'un repository, Hibernate donne sa propre erreur. */
	@ExceptionHandler({ DataIntegrityViolationException.class, ConstraintViolationException.class })
	ModelAndView doublon() {
		return page(HttpStatus.CONFLICT, "Cet enregistrement existe déjà ou est encore utilisé.", "Changez le nom, ou rechargez la page.");
	}

	@ExceptionHandler(MaxUploadSizeExceededException.class)
	ModelAndView tropGros() {
		return page(HttpStatus.CONTENT_TOO_LARGE, "Cet envoi est trop lourd.",
				"Choisissez des PDF de 10 Mo au maximum chacun, et 40 Mo au maximum ensemble.");
	}

	private ModelAndView page(HttpStatus statut, String cause, String aide) {
		ModelAndView page = new ModelAndView("refus", statut);
		page.addObject("cause", cause).addObject("aide", aide).addObject("maintenant", horloge.instant());
		return page;
	}

	/** Affiche un refus en haut du formulaire, qui garde ce que la personne a saisi. */
	public static void afficher(Model page, RegleNonRespectee refus) {
		page.addAttribute("refus", refus);
	}
}
