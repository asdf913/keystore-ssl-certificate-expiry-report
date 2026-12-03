import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.function.Predicate;

import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.function.FailableFunction;
import org.apache.commons.lang3.time.DateUtils;

public class KeystoreCertificateExpiryReport {

	public static void main(final String[] args)
			throws KeyStoreException, IOException, NoSuchAlgorithmException, CertificateException, ParseException {
		//
		final Map<String, String> map = toMap(args);
		//
		if (map == null || map.isEmpty()) {
			//
			System.out.println("Please pass the file name");
			//
			return;
			//
		} // if
			//
		final File file = testAndApply(Objects::nonNull, get(map, "file"), File::new, null);
		//
		System.out.println("file=" + getAbsolutePath(file));
		//
		Date date = null;
		//
		if (containsKey(map, "date")) {
			//
			date = new SimpleDateFormat("yyyy-MM-dd").parse(get(map, "date"));
			//
		} else {
			//
			date = new Date();
			//
		} // if
			//
		final DateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		//
		System.out.println("date=" + format(df, date));
		//
		final KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
		//
		try (final InputStream is = testAndApply(x -> x != null && x.exists() && x.isFile() && x.canRead(), file,
				FileInputStream::new, null)) {
			//
			Enumeration<String> aliases = null;
			//
			if (keyStore != null) {
				//
				keyStore.load(is, toCharArray(get(map, "password")));
				//
				aliases = keyStore.aliases();
				//
			} // if
				//
			String alias = null;
			//
			Certificate certificate = null;
			//
			X509Certificate x509Certificate = null;
			//
			Map<String, X509Certificate> x509CertificateMap = null;
			//
			while (aliases != null && aliases.hasMoreElements() && keyStore != null) {
				//
				if ((certificate = keyStore.getCertificate(alias = aliases.nextElement())) == null) {
					//
					continue;
					//
				} // if
					//
				if ((x509Certificate = cast(X509Certificate.class, certificate)) != null
						&& DateUtils.truncatedCompareTo(getNotAfter(x509Certificate), date, Calendar.DATE) <= 0) {
					//
					put(x509CertificateMap = ObjectUtils.getIfNull(x509CertificateMap, LinkedHashMap::new), alias,
							x509Certificate);
					//
				} // if
					//
			} // while
				//
			if (x509CertificateMap != null && x509CertificateMap.entrySet() != null
					&& x509CertificateMap.entrySet().iterator() != null) {
				//
				final int maxKeyLength = x509CertificateMap.keySet().stream().mapToInt(StringUtils::length).max()
						.orElse(0);
				//
				for (final Entry<String, X509Certificate> entry : x509CertificateMap.entrySet()) {
					//
					if (entry == null) {
						//
						continue;
						//
					} // if
						//
					System.out.println(StringUtils.rightPad(entry.getKey(), maxKeyLength) + " "
							+ format(df, getNotAfter(entry.getValue())));
					//
				} // for
					//
			} // if
				//
		} // try
			//
	}

	private static String getAbsolutePath(final File instance) {
		return instance != null && instance.getPath() != null ? instance.getAbsolutePath() : null;
	}

	private static String format(final DateFormat instance, final Date date) {
		return instance != null ? instance.format(date) : null;
	}

	private static Date getNotAfter(final X509Certificate instance) {
		return instance != null ? instance.getNotAfter() : null;
	}

	private static boolean containsKey(final Map<?, ?> instance, final Object key) {
		return instance != null && instance.containsKey(key);
	}

	private static <V> V get(final Map<?, V> instance, final Object key) {
		return instance != null ? instance.get(key) : null;
	}

	private static Map<String, String> toMap(final String... ss) {
		//
		String s = null;
		//
		Map<String, String> map = null;
		//
		for (int i = 0; i < length(ss); i++) {
			//
			if (Objects.equals(s = ArrayUtils.get(ss, i), "=")) {
				//
				put(map = ObjectUtils.getIfNull(map, LinkedHashMap::new), "", "");
				//
			} else if (s != null && s.length() == 2 && s.charAt(0) == '=') {
				//
				put(map = ObjectUtils.getIfNull(map, LinkedHashMap::new), "", s.substring(1, s.length()));
				//
			} else if (s != null && s.length() == 2 && s.charAt(s.length() - 1) == '=') {
				//
				put(map = ObjectUtils.getIfNull(map, LinkedHashMap::new), s.substring(0, s.length() - 1), "");
				//
			} else if (s != null && s.indexOf('=') >= 0 && s.indexOf('=') == s.lastIndexOf('=')) {
				//
				put(map = ObjectUtils.getIfNull(map, LinkedHashMap::new), StringUtils.substringBefore(s, '='),
						StringUtils.substringAfter(s, '='));
				//
			} else if (s != null && s.length() > 2 && s.indexOf('=') != s.lastIndexOf('=')) {
				//
				put(map = ObjectUtils.getIfNull(map, LinkedHashMap::new), StringUtils.substring(s, 0, s.indexOf('=')),
						StringUtils.substring(s, s.indexOf('=') + 1));
				//
			} // if
				//
		} // for
			//
		return map;
		//
	}

	private static int length(final Object[] instance) {
		return instance != null ? instance.length : 0;
	}

	private static <K, V> void put(final Map<K, V> instance, final K key, final V value) {
		if (instance != null) {
			instance.put(key, value);
		}
	}

	private static <T> T cast(final Class<T> clz, final Object instance) {
		return clz != null && clz.isInstance(instance) ? clz.cast(instance) : null;
	}

	private static char[] toCharArray(final String instance) {
		return instance != null ? instance.toCharArray() : null;
	}

	private static <T, R, E extends Throwable> R testAndApply(final Predicate<T> predicate, final T value,
			final FailableFunction<T, R, E> functionTrue, final FailableFunction<T, R, E> functionFalse) throws E {
		return test(predicate, value) ? apply(functionTrue, value) : apply(functionFalse, value);
	}

	private static <T> boolean test(final Predicate<T> instance, final T value) {
		return instance != null && instance.test(value);
	}

	private static <T, R, E extends Throwable> R apply(final FailableFunction<T, R, E> instance, final T value)
			throws E {
		return instance != null ? instance.apply(value) : null;
	}

}