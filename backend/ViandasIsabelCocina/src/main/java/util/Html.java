package util;

/**
 * Escapado de texto para imprimir en JSP sin riesgo de XSS.
 */
public final class Html {

	private Html() {
	}

	/** Escapa un valor para usarlo como texto HTML o dentro de un atributo entre comillas. */
	public static String esc(Object valor) {
		if (valor == null) {
			return "";
		}
		String texto = String.valueOf(valor);
		StringBuilder sb = new StringBuilder(texto.length() + 16);
		for (int i = 0; i < texto.length(); i++) {
			char c = texto.charAt(i);
			switch (c) {
				case '&': sb.append("&amp;"); break;
				case '<': sb.append("&lt;"); break;
				case '>': sb.append("&gt;"); break;
				case '"': sb.append("&quot;"); break;
				case '\'': sb.append("&#39;"); break;
				default: sb.append(c);
			}
		}
		return sb.toString();
	}

	/**
	 * Escapa un valor para ponerlo dentro de un string JavaScript entre comillas
	 * que a su vez esta en un atributo HTML (por ejemplo onsubmit="confirm('...')").
	 */
	public static String escJs(Object valor) {
		if (valor == null) {
			return "";
		}
		String texto = String.valueOf(valor);
		StringBuilder sb = new StringBuilder(texto.length() + 16);
		for (int i = 0; i < texto.length(); i++) {
			char c = texto.charAt(i);
			if (Character.isLetterOrDigit(c) || c == ' ' || c == '.' || c == ',' || c == '-' || c == '_') {
				sb.append(c);
			} else {
				sb.append(String.format("\\u%04x", (int) c));
			}
		}
		return esc(sb.toString());
	}
}
