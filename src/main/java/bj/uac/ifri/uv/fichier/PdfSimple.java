package bj.uac.ifri.uv.fichier;

import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

/** Fabrique un PDF d'une page, sans bibliothèque : il ne sert qu'aux données de démonstration. */
public final class PdfSimple {

	private static final Charset LATIN = Charset.forName("windows-1252");

	private PdfSimple() {
	}

	public static byte[] page(String titre, String texte) {
		String dessin = "BT /F1 22 Tf 60 760 Td (" + proteger(titre) + ") Tj 0 -36 Td /F1 13 Tf (" + proteger(texte) + ") Tj ET";
		List<String> objets = List.of("<< /Type /Catalog /Pages 2 0 R >>",
				"<< /Type /Pages /Kids [3 0 R] /Count 1 >>",
				"<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >>",
				"<< /Length " + dessin.length() + " >>\nstream\n" + dessin + "\nendstream",
				"<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>");
		StringBuilder pdf = new StringBuilder("%PDF-1.4\n");
		List<Integer> places = new ArrayList<>();
		for (String objet : objets) {
			places.add(pdf.length());
			pdf.append(places.size()).append(" 0 obj\n").append(objet).append("\nendobj\n");
		}
		int table = pdf.length();
		pdf.append("xref\n0 6\n0000000000 65535 f \n");
		places.forEach(place -> pdf.append("%010d 00000 n \n".formatted(place)));
		pdf.append("trailer << /Size 6 /Root 1 0 R >>\nstartxref\n").append(table).append("\n%%EOF\n");
		return pdf.toString().getBytes(LATIN);
	}

	private static String proteger(String texte) {
		return texte.replaceAll("([\\\\()])", "\\\\$1");
	}
}
