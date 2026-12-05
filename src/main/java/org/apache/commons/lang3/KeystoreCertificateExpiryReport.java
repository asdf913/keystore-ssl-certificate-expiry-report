package org.apache.commons.lang3;

import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.lang.reflect.Member;
import java.lang.reflect.Proxy;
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
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.function.FailableBooleanSupplier;
import org.apache.commons.lang3.function.FailableFunction;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.Multimaps;

import io.github.toolfactory.narcissus.Narcissus;

public class KeystoreCertificateExpiryReport {

	private static final Logger LOG = LoggerFactory.getLogger(KeystoreCertificateExpiryReport.class);

	private static final String VALUE = "value";

	private static class ClassVisitorImpl extends ClassVisitor {

		private MethodVisitor mv = null;

		private ClassVisitorImpl(final MethodVisitor mv) {
			//
			super(Opcodes.ASM9);
			//
			this.mv = mv;
			//
		}

		@Override
		public MethodVisitor visitMethod(final int access, final String name, final String descriptor,
				final String signature, final String[] exceptions) {
			//
			return Objects.equals(name, "engineLoad") ? mv
					: super.visitMethod(access, name, descriptor, signature, exceptions);
			//
		}

	}

	private static class MethodVisitorImpl extends MethodVisitor {

		private boolean athrowFound = false;

		private boolean dataInputStreamReadIntFound = false;

		private Multimap<Integer, Integer> multimap = null;

		@Target(ElementType.FIELD)
		@Retention(RetentionPolicy.RUNTIME)
		private @interface Note {
			String value();
		}

		@Note("Last Opcode")
		private int lastOpcode;

		private int varIndex;

		private MethodVisitorImpl() {
			super(Opcodes.ASM9);
		}

		@Override
		public void visitInsn(final int opcode) {
			//
			if (!dataInputStreamReadIntFound || athrowFound) {
				//
				return;
				//
			} // if
				//
			if (opcode == Opcodes.ATHROW) {
				//
				athrowFound = true;
				//
			} // if
				//
			if (lastOpcode == Opcodes.ILOAD) {
				//
				if (opcode == Opcodes.ICONST_1) {
					//
					put(multimap = ObjectUtils.getIfNull(multimap, LinkedHashMultimap::create),
							Integer.valueOf(varIndex), Integer.valueOf(1));
					//
				} else if (opcode == Opcodes.ICONST_2) {
					//
					put(multimap = ObjectUtils.getIfNull(multimap, LinkedHashMultimap::create),
							Integer.valueOf(varIndex), Integer.valueOf(2));
					//
				} // if
					//
			} // if
				//
		}

		@Override
		public void visitLdcInsn(final Object value) {
			//
			if (athrowFound) {
				//
				return;
				//
			} // if
				//
			if (Boolean.logicalAnd(lastOpcode == Opcodes.ILOAD, value instanceof Integer)) {
				//
				put(multimap = ObjectUtils.getIfNull(multimap, LinkedHashMultimap::create), Integer.valueOf(varIndex),
						cast(Integer.class, value));
			} // if
				//
		}

		private static <K, V> void put(final Multimap<K, V> instance, final K key, final V value) {
			if (instance != null) {
				instance.put(key, value);
			}
		}

		@Override
		public void visitMethodInsn(int opcode, String owner, String name, String descriptor, boolean isInterface) {
			//
			if (!dataInputStreamReadIntFound && Objects.equals(owner, "java/io/DataInputStream")
					&& Objects.equals(name, "readInt")) {
				//
				dataInputStreamReadIntFound = true;
				//
			} // if
				//
			if (!dataInputStreamReadIntFound) {
				//
				return;
				//
			} // if
				//
		}

		@Override
		public void visitVarInsn(final int opcode, final int varIndex) {
			//
			if (Boolean.logicalOr(athrowFound, !dataInputStreamReadIntFound)) {
				//
				return;
				//
			} // if
				//
			lastOpcode = opcode;
			//
			this.varIndex = varIndex;
			//
		}

	}

	public static void main(final String[] args) throws KeyStoreException, IOException, NoSuchAlgorithmException,
			CertificateException, ParseException, ClassNotFoundException {
		//
		final Map<String, String> map = toMap(args);
		//
		if (MapUtils.isEmpty(map)) {
			//
			info(LOG, "Please pass a file");
			//
			return;
			//
		} // if
			//
		final File file = testAndApply(Objects::nonNull, MapUtils.getObject(map, "file"), File::new, null);
		//
		if (Boolean.logicalOr(!exists(file), !isFile(file))) {
			//
			info(LOG, "Please pass a valid file");
			//
			return;
			//
		} else if (!canRead(file)) {
			//
			info(LOG, "Please pass a readable file");
			//
			return;
			//
		} // if
			//
		info(LOG, "file={}", getAbsolutePath(file));
		//
		Date date = null;
		//
		if (containsKey(map, "date")) {
			//
			date = new SimpleDateFormat("yyyy-MM-dd").parse(MapUtils.getObject(map, "date"));
			//
		} else {
			//
			date = new Date();
			//
		} // if
			//
		final DateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		//
		info(LOG, "date={}", format(df, date));
		//
		final KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
		//
		final Class<?> clz = Class.forName("sun.security.provider.JavaKeyStore");
		//
		Multimap<Integer, Integer> multimap = null;
		//
		try (final InputStream is = getResourceAsStream(clz,
				String.format("/%1$s.class", replace(getName(clz), '.', '/')))) {
			//
			final ClassReader cr = new ClassReader(is);
			//
			final MethodVisitorImpl mvi = new MethodVisitorImpl();
			//
			cr.accept(new ClassVisitorImpl(mvi), 0);
			//
			multimap = transformKey(mvi.multimap);
			//
		} // try
			//
		if (!isValidKeyStore(file, multimap)) {
			//
			info(LOG, "Please pass a valid keystore file");
			//
			return;
			//
		} // if
			//
		try (final InputStream is = new FileInputStream(file)) {
			//
			load(keyStore, is, toCharArray(MapUtils.getObject(map, "password")));
			//
			final Enumeration<String> aliases = aliases(keyStore);
			//
			String alias = null;
			//
			Certificate certificate = null;
			//
			X509Certificate x509Certificate = null;
			//
			Map<String, X509Certificate> x509CertificateMap = null;
			//
			while (hasMoreElements(aliases)) {
				//
				if ((certificate = getCertificate(keyStore, alias = nextElement(aliases))) == null) {
					//
					continue;
					//
				} // if
					//
				if (DateUtils.truncatedCompareTo(
						getNotAfter(x509Certificate = cast(X509Certificate.class, certificate)), date,
						Calendar.DATE) <= 0) {
					//
					put(x509CertificateMap = ObjectUtils.getIfNull(x509CertificateMap, LinkedHashMap::new), alias,
							x509Certificate);
					//
				} // if
					//
			} // while
				//
			if (iterator(entrySet(x509CertificateMap)) != null) {
				//
				final int maxKeyLength = orElse(max(mapToInt(stream(keySet(x509CertificateMap)), StringUtils::length)),
						0);
				//
				for (final Entry<String, X509Certificate> entry : entrySet(x509CertificateMap)) {
					//
					info(LOG, "{} {}", StringUtils.rightPad(getKey(entry), maxKeyLength),
							format(df, getNotAfter(getValue(entry))));
					//
				} // for
					//
			} // if
				//
		} // try
			//
	}

	private static <V> Multimap<Integer, V> transformKey(final Multimap<Integer, V> instance) {
		//
		final Optional<Integer> optional = min(stream(keySet(instance)), ObjectUtils::compare);
		//
		if (optional != null && optional.isPresent() && optional.get() != null) {
			//
			return collect(stream(entries(instance)), Multimaps.toMultimap(entry -> {
				//
				final Integer key = getKey(entry);
				//
				return key != null ? Integer.valueOf(key.intValue() - optional.get().intValue()) : key;
				//
			}, KeystoreCertificateExpiryReport::getValue, LinkedHashMultimap::create));
			//
		} // if
			//
		return instance;
		//
	}

	private static boolean isValidKeyStore(final File file, final Multimap<Integer, Integer> multimap)
			throws IOException {
		//
		try (final InputStream is = testAndApply(
				f -> and(f, KeystoreCertificateExpiryReport::exists, KeystoreCertificateExpiryReport::isFile), file,
				FileInputStream::new, null);
				final DataInputStream dis = testAndApply(Objects::nonNull, is, DataInputStream::new, null)) {
			//
			final List<Integer> keys = collect(sorted(stream(keySet(multimap))), Collectors.toList());
			//
			Collection<Integer> collection = null;
			//
			Integer integer = null;
			//
			int readInt = 0;
			//
			Set<Boolean> booleans = null;
			//
			boolean valid = true;
			//
			for (int i = 0; i < IterableUtils.size(keys); i++) {
				//
				if (!isValidKeyStore(get(multimap, IterableUtils.get(keys, i)), dis) && !(valid = false)) {
					//
					break;
					//
				} // if
					//
			} // for
				//
			return and(valid, () -> available(dis) >= 4);
			//
		} // try
			//
	}

	private static boolean isValidKeyStore(final Collection<Integer> collection, final DataInputStream dis)
			throws IOException {
		//
		Integer integer = null;
		//
		if (IterableUtils.size(collection) == 1) {
			//
			if (((integer = IterableUtils.get(collection, 0)) == null || dis == null || available(dis) < 4
					|| dis.readInt() != integer.intValue())) {
				//
				return false;
				//
			} // if
				//
		} else if (IterableUtils.size(collection) > 1) {
			//
			if (available(dis) < 4) {
				//
				return false;
				//
			} // if
				//
			final int readInt = dis.readInt();
			//
			Set<Boolean> booleans = null;
			//
			for (int j = 0; j < IterableUtils.size(collection); j++) {
				//
				add(booleans = ObjectUtils.getIfNull(booleans, LinkedHashSet::new),
						(integer = IterableUtils.get(collection, j)) != null && integer.intValue() == readInt);
				//
			} // for
				//
			if (CollectionUtils.isEqualCollection(booleans, Collections.singleton(Boolean.FALSE))) {
				//
				return false;
				//
			} // if
				//
		} // if
			//
		return true;
		//

	}

	private static <E extends Throwable> boolean and(final boolean condition,
			final FailableBooleanSupplier<E> failableBooleanSupplier) throws E {
		return condition && failableBooleanSupplier != null && failableBooleanSupplier.getAsBoolean();
	}

	private static int available(final InputStream instance) throws IOException {
		return instance != null ? instance.available() : 0;
	}

	private static <T> boolean and(final T value, final Predicate<T> a, final Predicate<T> b) {
		return test(a, value) && test(b, value);
	}

	private static <K, V> Collection<Entry<K, V>> entries(final Multimap<K, V> instance) {
		return instance != null ? instance.entries() : null;
	}

	private static <T> Optional<T> min(final Stream<T> instance, final Comparator<? super T> comparator) {
		return instance != null ? instance.min(comparator) : null;
	}

	private static boolean canRead(final File instance) {
		return instance != null && instance.getPath() != null && instance.canRead();
	}

	private static boolean isFile(final File instance) {
		return instance != null && instance.getPath() != null && instance.isFile();
	}

	private static boolean exists(final File instance) {
		return instance != null && instance.getPath() != null && instance.exists();
	}

	private static InputStream getResourceAsStream(final Class<?> clz, final String name) {
		//
		if (clz == null) {
			//
			return null;
			//
		} // if
			//
		final Field value = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(stream(FieldUtils.getAllFieldsList(getClass(name))),
						f -> Objects.equals(getName(f), VALUE)), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		return value == null || Narcissus.getField(name, value) != null ? clz.getResourceAsStream(name) : null;
		//
	}

	private static String replace(final String instance, final char target, final char replacement) {
		//
		if (instance == null) {
			//
			return null;
			//
		} // if
			//
		final Field field = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(
						stream(testAndApply(Objects::nonNull, getClass(instance), FieldUtils::getAllFieldsList, null)),
						x -> Objects.equals(getName(x), VALUE)), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		return field == null || Narcissus.getField(instance, field) != null ? instance.replace(target, replacement)
				: instance;
		//
	}

	private static <K, V> Collection<V> get(final Multimap<K, V> instance, final K key) {
		return instance != null ? instance.get(key) : null;
	}

	private static <E> void add(final Collection<E> instance, final E item) {
		if (instance != null) {
			instance.add(item);
		}
	}

	private static <K, V> Collection<Entry<K, V>> entrySet(final Map<K, V> instance) {
		return instance != null ? instance.entrySet() : null;
	}

	private static <T> Iterator<T> iterator(final Iterable<T> instance) {
		return instance != null ? instance.iterator() : null;
	}

	private static Enumeration<String> aliases(final KeyStore instance) throws KeyStoreException {
		//
		if (instance == null) {
			//
			return null;
			//
		} // if
			//
		final Field field = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(
						stream(testAndApply(Objects::nonNull, getClass(instance), FieldUtils::getAllFieldsList, null)),
						f -> Objects.equals(getName(f), "initialized")), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		return field == null
				|| (Objects.equals(field.getType(), Boolean.TYPE) && Narcissus.getBooleanField(instance, field))
						? instance.aliases()
						: null;
		//
	}

	private static void load(final KeyStore instance, final InputStream is, final char[] password)
			throws NoSuchAlgorithmException, CertificateException, IOException {
		//
		if (instance == null) {
			//
			return;
			//
		} // if
			//
		final Field field = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(
						stream(testAndApply(Objects::nonNull, getClass(instance), FieldUtils::getAllFieldsList, null)),
						f -> Objects.equals(getName(f), "keyStoreSpi")), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		if (field == null || Narcissus.getField(instance, field) != null) {
			//
			instance.load(is, password);
			//
		} // if
			//
	}

	private static void info(final Logger instance, final String format, final Object... arguments) {
		if (instance != null) {
			instance.info(format, arguments);
		}
	}

	private static Certificate getCertificate(final KeyStore instance, final String alias) throws KeyStoreException {
		//
		if (instance == null) {
			//
			return null;
			//
		} // if
			//
		final Field field = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(
						stream(testAndApply(Objects::nonNull, getClass(instance), FieldUtils::getAllFieldsList, null)),
						f -> Objects.equals(getName(f), "initialized")), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		return field == null
				|| (Objects.equals(field.getType(), Boolean.TYPE) && Narcissus.getBooleanField(instance, field))
						? instance.getCertificate(alias)
						: null;
		//
	}

	private static <E> E nextElement(final Enumeration<E> instance) {
		return instance != null ? instance.nextElement() : null;
	}

	private static boolean hasMoreElements(final Enumeration<?> instance) {
		return instance != null && instance.hasMoreElements();
	}

	private static <K> K getKey(final Entry<K, ?> instance) {
		return instance != null ? instance.getKey() : null;
	}

	private static <V> V getValue(final Entry<?, V> instance) {
		return instance != null ? instance.getValue() : null;
	}

	private static int orElse(final OptionalInt instance, final int defaultValue) {
		return instance != null ? instance.orElse(defaultValue) : defaultValue;
	}

	private static OptionalInt max(final IntStream instance) {
		return instance != null ? instance.max() : null;
	}

	private static <T> IntStream mapToInt(final Stream<T> instance, final ToIntFunction<T> mapper) {
		return instance != null ? instance.mapToInt(mapper) : null;
	}

	private static <K> Set<K> keySet(final Multimap<K, ?> instance) {
		return instance != null ? instance.keySet() : null;
	}

	private static <K> Set<K> keySet(final Map<K, ?> instance) {
		return instance != null ? instance.keySet() : null;
	}

	private static String getAbsolutePath(final File instance) {
		return instance != null && instance.getPath() != null ? instance.getAbsolutePath() : null;
	}

	private static String format(final DateFormat instance, final Date date) {
		//
		if (instance == null) {
			//
			return null;
			//
		} // if
			//
		final Field field = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(
						stream(testAndApply(Objects::nonNull, getClass(instance), FieldUtils::getAllFieldsList, null)),
						x -> Objects.equals(getName(x), "numberFormat")), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		return field == null || Narcissus.getField(instance, field) != null ? instance.format(date) : null;
		//
	}

	private static Date getNotAfter(final X509Certificate instance) {
		//
		if (instance == null) {
			//
			return null;
			//
		} // if
			//
		final Field field = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(
						stream(testAndApply(Objects::nonNull, getClass(instance), FieldUtils::getAllFieldsList, null)),
						x -> Objects.equals(getName(x), "info")), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		return field == null || Narcissus.getField(instance, field) != null ? instance.getNotAfter() : null;
		//
	}

	private static boolean containsKey(final Map<?, ?> instance, final Object key) {
		return instance != null && instance.containsKey(key);
	}

	private static Map<String, String> toMap(final String... ss) {
		//
		String s = null;
		//
		Map<String, String> map = null;
		//
		Field field = null;
		//
		for (int i = 0; i < length(ss); i++) {
			//
			if (field == null) {
				//
				field = testAndApply(x -> IterableUtils.size(x) == 1,
						collect(filter(stream(FieldUtils.getAllFieldsList(String.class)),
								x -> Objects.equals(getName(x), VALUE)), Collectors.toList()),
						x -> IterableUtils.get(x, 0), null);
				//
			} // if
				//
			if ((s = ArrayUtils.get(ss, i)) == null || (field != null && Narcissus.getField(s, field) == null)) {
				//
				continue;
				//
			} // if
				//
			if (Objects.equals(s, "=")) {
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
		//
		if (instance == null) {
			//
			return null;
			//
		} // if
			//
		final Field field = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(
						stream(testAndApply(Objects::nonNull, getClass(instance), FieldUtils::getAllFieldsList, null)),
						x -> Objects.equals(getName(x), VALUE)), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		return field == null || Narcissus.getField(instance, field) != null ? instance.toCharArray() : null;
		//
	}

	private static String getName(final Class<?> instance) {
		return instance != null ? instance.getName() : null;
	}

	private static String getName(final Member instance) {
		return instance != null ? instance.getName() : null;
	}

	private static <T> Stream<T> sorted(final Stream<T> instance) {
		return instance != null ? instance.sorted() : instance;
	}

	private static <T, R, A> R collect(final Stream<T> instance, final Collector<? super T, A, R> collector) {
		return instance != null && (collector != null || Proxy.isProxyClass(getClass(instance)))
				? instance.collect(collector)
				: null;
	}

	private static <T> Stream<T> filter(final Stream<T> instance, final Predicate<? super T> predicate) {
		return instance != null ? instance.filter(predicate) : instance;
	}

	private static <T> Stream<T> stream(final Collection<T> instance) {
		return instance != null ? instance.stream() : null;
	}

	private static Class<?> getClass(final Object instance) {
		return instance != null ? instance.getClass() : null;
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