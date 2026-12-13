package org.apache.commons.lang3;

import java.awt.Component;
import java.awt.GraphicsEnvironment;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.management.RuntimeMXBean;
import java.lang.reflect.Array;
import java.lang.reflect.Executable;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Member;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.security.cert.X509Certificate;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.chrono.ChronoZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.BooleanSupplier;
import java.util.function.IntUnaryOperator;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import javax.swing.AbstractButton;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableModel;
import javax.swing.text.Document;
import javax.swing.text.JTextComponent;
import javax.swing.text.PlainDocument;

import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.function.FailableFunction;
import org.apache.commons.lang3.function.FailableSupplier;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.apache.commons.lang3.stream.Streams.FailableStream;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.github.lgooddatepicker.components.DatePicker;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import com.google.common.reflect.Reflection;

import io.github.toolfactory.narcissus.Narcissus;

class KeystoreCertificateExpiryReportTest {

	private static Method METHOD_GET_NAME_MEMBER, METHOD_GET_NAME_CLASS, METHOD_GET_CLASS, METHOD_TO_MAP, METHOD_CAST,
			METHOD_TO_CHAR_ARRAY, METHOD_COLLECT, METHOD_ADD, METHOD_EXISTS, METHOD_GET_ABSOLUTE_PATH,
			METHOD_IS_VALID_KEY_STORE, METHOD_FILTER, METHOD_TEST_AND_APPLY, METHOD_CONTAINS, METHOD_APPEND,
			METHOD_MATCHER, METHOD_IS_STATIC, METHOD_INDEX_OF, METHOD_OR, METHOD_GET_PARAMETER_COUNT,
			METHOD_GET_PARAMETER_TYPES, METHOD_TO_LOCAL_DATE, METHOD_AT_ZONE, METHOD_SET_TEXT_J_TEXT_COMPONENT,
			METHOD_SET_TEXT_J_LABEL, METHOD_GET_TEXT, METHOD_ENDS_WITH, METHOD_FIND, METHOD_GROUP,
			METHOD_GET_AS_BOOLEAN_AND_GET, METHOD_IS_ASSIGNABLE_FROM, METHOD_ADD_ROW, METHOD_REMOVE_ROW,
			METHOD_SET_DATE, METHOD_WRITE, METHOD_CREATE_TABLE_CELL_RENDERER = null;

	@BeforeClass
	private static void beforeClass() throws NoSuchMethodException {
		//
		final Class<?> clz = KeystoreCertificateExpiryReport.class;
		//
		(METHOD_GET_NAME_MEMBER = clz.getDeclaredMethod("getName", Member.class)).setAccessible(true);
		//
		(METHOD_GET_NAME_CLASS = clz.getDeclaredMethod("getName", Class.class)).setAccessible(true);
		//
		(METHOD_GET_CLASS = clz.getDeclaredMethod("getClass", Object.class)).setAccessible(true);
		//
		(METHOD_TO_MAP = clz.getDeclaredMethod("toMap", String[].class)).setAccessible(true);
		//
		(METHOD_CAST = clz.getDeclaredMethod("cast", Class.class, Object.class)).setAccessible(true);
		//
		(METHOD_TO_CHAR_ARRAY = clz.getDeclaredMethod("toCharArray", String.class)).setAccessible(true);
		//
		(METHOD_COLLECT = clz.getDeclaredMethod("collect", Stream.class, Collector.class)).setAccessible(true);
		//
		(METHOD_ADD = clz.getDeclaredMethod("add", Collection.class, Object.class)).setAccessible(true);
		//
		(METHOD_EXISTS = clz.getDeclaredMethod("exists", File.class)).setAccessible(true);
		//
		(METHOD_GET_ABSOLUTE_PATH = clz.getDeclaredMethod("getAbsolutePath", File.class)).setAccessible(true);
		//
		(METHOD_IS_VALID_KEY_STORE = clz.getDeclaredMethod("isValidKeyStore", File.class, Multimap.class))
				.setAccessible(true);
		//
		(METHOD_FILTER = clz.getDeclaredMethod("filter", Stream.class, Predicate.class)).setAccessible(true);
		//
		(METHOD_TEST_AND_APPLY = clz.getDeclaredMethod("testAndApply", Predicate.class, Object.class,
				FailableFunction.class, FailableFunction.class)).setAccessible(true);
		//
		(METHOD_CONTAINS = clz.getDeclaredMethod("contains", Collection.class, Object.class)).setAccessible(true);
		//
		(METHOD_APPEND = clz.getDeclaredMethod("append", StringBuilder.class, String.class)).setAccessible(true);
		//
		(METHOD_MATCHER = clz.getDeclaredMethod("matcher", Pattern.class, String.class)).setAccessible(true);
		//
		(METHOD_IS_STATIC = clz.getDeclaredMethod("isStatic", Member.class)).setAccessible(true);
		//
		(METHOD_INDEX_OF = clz.getDeclaredMethod("indexOf", String.class, String.class)).setAccessible(true);
		//
		(METHOD_OR = clz.getDeclaredMethod("or", Boolean.TYPE, Boolean.TYPE, boolean[].class)).setAccessible(true);
		//
		(METHOD_GET_PARAMETER_COUNT = clz.getDeclaredMethod("getParameterCount", Executable.class)).setAccessible(true);
		//
		(METHOD_GET_PARAMETER_TYPES = clz.getDeclaredMethod("getParameterTypes", Executable.class)).setAccessible(true);
		//
		(METHOD_TO_LOCAL_DATE = clz.getDeclaredMethod("toLocalDate", ZonedDateTime.class)).setAccessible(true);
		//
		(METHOD_AT_ZONE = clz.getDeclaredMethod("atZone", Instant.class, ZoneId.class)).setAccessible(true);
		//
		(METHOD_SET_TEXT_J_TEXT_COMPONENT = clz.getDeclaredMethod("setText", JTextComponent.class, String.class))
				.setAccessible(true);
		//
		(METHOD_SET_TEXT_J_LABEL = clz.getDeclaredMethod("setText", JLabel.class, String.class)).setAccessible(true);
		//
		(METHOD_GET_TEXT = clz.getDeclaredMethod("getText", JTextComponent.class)).setAccessible(true);
		//
		(METHOD_ENDS_WITH = clz.getDeclaredMethod("endsWith", String.class, String.class)).setAccessible(true);
		//
		(METHOD_FIND = clz.getDeclaredMethod("find", Matcher.class)).setAccessible(true);
		//
		(METHOD_GROUP = clz.getDeclaredMethod("group", MatchResult.class)).setAccessible(true);
		//
		(METHOD_GET_AS_BOOLEAN_AND_GET = clz.getDeclaredMethod("getAsBooleanAndGet", BooleanSupplier.class,
				Supplier.class)).setAccessible(true);
		//
		(METHOD_IS_ASSIGNABLE_FROM = clz.getDeclaredMethod("isAssignableFrom", Class.class, Class.class))
				.setAccessible(true);
		//
		(METHOD_ADD_ROW = clz.getDeclaredMethod("addRow", DefaultTableModel.class, Object[].class)).setAccessible(true);
		//
		(METHOD_REMOVE_ROW = clz.getDeclaredMethod("removeRow", DefaultTableModel.class, Integer.TYPE))
				.setAccessible(true);
		//
		(METHOD_SET_DATE = clz.getDeclaredMethod("setDate", DatePicker.class, LocalDate.class)).setAccessible(true);
		//
		(METHOD_WRITE = clz.getDeclaredMethod("write", Workbook.class, OutputStream.class)).setAccessible(true);
		//
		(METHOD_CREATE_TABLE_CELL_RENDERER = clz.getDeclaredMethod("createTableCellRenderer", TableCellRenderer.class))
				.setAccessible(true);
		//
	}

	private static class IH implements InvocationHandler {

		private Boolean test, containsKey, hasMoreElements, add, contains, getAsBoolean;

		private Integer size, modifiers, applyAsInt, rowCount, columnCount, physicalNumberOfCells, physicalNumberOfRows;

		private Document document;

		@Override
		public Object invoke(final Object proxy, final Method method, final Object[] args) throws Throwable {
			//
			if (Objects.equals(getReturnType(method), Void.TYPE)) {
				//
				return null;
				//
			} // if
				//
			final String name = getName(method);
			//
			if (Boolean.logicalOr(Boolean.logicalAnd(proxy instanceof Iterable, Objects.equals(name, "iterator")),
					Boolean.logicalAnd(proxy instanceof CharSequence, Objects.equals(name, "chars")))) {
				//
				return null;
				//
			} // if
				//
			if (proxy instanceof Map) {
				//
				if (contains(Arrays.asList("put", "keySet", "entrySet"), name)) {
					//
					return null;
					//
				} else if (Objects.equals(name, "containsKey")) {
					//
					return containsKey;
					//
				} // if
					//
			} else if (Boolean.logicalOr(proxy instanceof Predicate, proxy instanceof BiPredicate)
					&& Objects.equals(name, "test")) {
				//
				return test;
				//
			} else if (Boolean.logicalOr(proxy instanceof FailableFunction, proxy instanceof BiFunction)
					&& Objects.equals(name, "apply")) {
				//
				return null;
				//
			} else if (Boolean.logicalOr(proxy instanceof Member, proxy instanceof RuntimeMXBean)
					&& Objects.equals(name, "getName")) {
				//
				return null;
				//
			} else if (proxy instanceof Stream) {
				//
				if (contains(Arrays.asList("collect", "mapToInt", "min", "map"), name)) {
					//
					return null;
					//
				} else if (contains(Arrays.asList("filter", "sorted"), name)) {
					//
					return proxy;
					//
				} // if
					//
			} else if (proxy instanceof Collection) {
				//
				if (Objects.equals(name, "stream")) {
					//
					return null;
					//
				} else if (Objects.equals(name, "add")) {
					//
					return add;
					//
				} else if (Objects.equals(name, "size")) {
					//
					return size;
					//
				} else if (Objects.equals(name, "contains")) {
					//
					return contains;
					//
				} // if
					//
			} else if (proxy instanceof IntStream && Objects.equals(name, "max")) {
				//
				return null;
				//
			} else if (proxy instanceof Entry &&

					contains(Arrays.asList("getKey", "getValue"), name)) {
				//
				return null;
				//
			} else if (proxy instanceof Enumeration) {
				//
				if (Objects.equals(name, "hasMoreElements")) {
					//
					return hasMoreElements;
					//
				} else if (Objects.equals(name, "nextElement")) {
					//
					return null;
					//
				} // if
					//
			} else if (proxy instanceof Multimap && contains(Arrays.asList("get", "keySet", "entries"), name)) {
				//
				return null;
				//
			} else if (Boolean.logicalOr(proxy instanceof FailableSupplier, proxy instanceof Supplier)
					&& Objects.equals(name, "get")) {
				//
				return null;
				//
			} else if (proxy instanceof IntStream && contains(Arrays.asList("toArray", "map"), name)) {
				//
				return null;
				//
			} else if (proxy instanceof Member && Objects.equals(name, "getModifiers")) {
				//
				return modifiers;
				//
			} else if (proxy instanceof IntUnaryOperator && Objects.equals(name, "applyAsInt")) {
				//
				return applyAsInt;
				//
			} else if (proxy instanceof ChronoZonedDateTime && Objects.equals(name, "toInstant")) {
				//
				return null;
				//
			} else if (proxy instanceof BooleanSupplier && Objects.equals(name, "getAsBoolean")) {
				//
				return getAsBoolean;
				//
			} else if (proxy instanceof TableModel) {
				//
				if (Objects.equals(name, "getRowCount")) {
					//
					return rowCount;
					//
				} else if (Objects.equals(name, "getColumnCount")) {
					//
					return columnCount;
					//
				} else if (Objects.equals(name, "getValueAt")) {
					//
					return null;
					//
				} // if
					//
			} else if (proxy instanceof DocumentEvent && Objects.equals(name, "getDocument")) {
				//
				return document;
				//
			} else if (proxy instanceof Row) {
				//
				if (Objects.equals(name, "getPhysicalNumberOfCells")) {
					//
					return physicalNumberOfCells;
					//
				} else if (Objects.equals(name, "createCell")) {
					//
					return null;
					//
				} // if
					//
			} else if (proxy instanceof Sheet) {
				//
				if (Objects.equals(name, "getPhysicalNumberOfRows")) {
					//
					return physicalNumberOfRows;
					//
				} else if (contains(Arrays.asList("getRow", "createRow"), name)) {
					//
					return null;
					//
				} // if
					//
			} else if (proxy instanceof CreationHelper && Objects.equals(name, "createDataFormat")) {
				//
				return null;
				//
			} else if (proxy instanceof Workbook
					&& contains(Arrays.asList("getCreationHelper", "createCellStyle"), name)) {
				//
				return null;
				//
			} else if (proxy instanceof TableCellRenderer && Objects.equals(name, "getTableCellRendererComponent")) {
				//
				return null;
				//
			} // if
				//
			throw new Throwable(name);
			//
		}

	}

	private IH ih = null;

	private KeystoreCertificateExpiryReport instance = null;

	private DocumentEvent documentEvent = null;

	@BeforeMethod
	private void beforeMethod() throws Throwable {
		//
		documentEvent = Reflection.newProxy(DocumentEvent.class, ih = new IH());
		//
		instance = cast(KeystoreCertificateExpiryReport.class,
				Narcissus.allocateInstance(KeystoreCertificateExpiryReport.class));
		//
	}

	private static Class<?> getReturnType(final Method instance) {
		return instance != null ? instance.getReturnType() : null;
	}

	@Test
	private void testMain() throws Throwable {
		//
		KeystoreCertificateExpiryReport.main(new String[] { "gui=true" });
		//
		KeystoreCertificateExpiryReport.main(new String[] { "date=2001-02-0" });
		//
		KeystoreCertificateExpiryReport.main(new String[] { "date=2001-02-0a" });
		//
		KeystoreCertificateExpiryReport.main(new String[] { "file=." });
		//
		KeystoreCertificateExpiryReport.main(new String[] { "file=pom.xml" });
		//
		File file = null;
		//
		try {
			//
			if ((file = File.createTempFile(nextAlphabetic(RandomStringUtils.secureStrong(), 3), null)) != null) {
				//
				final String absolutePath = getAbsolutePath(file);
				//
				KeystoreCertificateExpiryReport.main(new String[] { "file=" + absolutePath, "date=2001-02-03" });
				//
				KeystoreCertificateExpiryReport.main(new String[] { "file=" + absolutePath, "date=2001-02-32" });
				//
				final Class<?> clz = Class.forName("sun.security.provider.JavaKeyStore");
				//
				Field field = getDeclaredField(clz, "MAGIC");
				//
				Integer magic = null;
				//
				if (isStatic(field) && field != null && Objects.equals(field.getType(), Integer.TYPE)) {
					//
					try (final OutputStream os = new FileOutputStream(file);
							final DataOutputStream dos = new DataOutputStream(os)) {
						//
						final int temp = Narcissus.getStaticIntField(getDeclaredField(clz, "MAGIC"));
						//
						dos.writeInt(temp);
						//
						magic = Integer.valueOf(temp);
						//
					} // try
						//
				} // if
					//
				KeystoreCertificateExpiryReport.main(new String[] { "file=" + absolutePath });
				//
				try (final OutputStream os = new FileOutputStream(file);
						final DataOutputStream dos = new DataOutputStream(os)) {
					//
					if (magic != null) {
						//
						dos.writeInt(magic.intValue());
						//
					} // if
						//
					dos.writeByte(1);
					//
				} // try
					//
				KeystoreCertificateExpiryReport.main(new String[] { "file=" + absolutePath });
				//
				final Field[] fs = clz != null ? clz.getDeclaredFields() : null;
				//
				String name = null;
				//
				int[] ints = null;
				//
				for (int i = 0; fs != null && i < fs.length; i++) {
					//
					if ((field = ArrayUtils.get(fs, i)) == null || (name = getName(field)) == null
							|| !name.startsWith("VERSION_") || !Objects.equals(field.getType(), Integer.TYPE)
							|| !Modifier.isStatic(field.getModifiers())) {
						//
						continue;
						//
					} // if
						//
					ints = ArrayUtils.add(ints, Narcissus.getStaticIntField(field));
					//
				} // for
					//
				if (ints != null && ints.length > 0) {
					//
					final int max = Arrays.stream(ints).max().orElse(0);
					//
					try (final OutputStream os = new FileOutputStream(file);
							final DataOutputStream dos = new DataOutputStream(os)) {
						//
						if (magic != null) {
							//
							dos.writeInt(magic.intValue());
							//
						} // if
							//
						dos.writeInt(max + 1);
						//
					} // try
						//
					KeystoreCertificateExpiryReport.main(new String[] { "file=" + absolutePath });
					//
					try (final OutputStream os = new FileOutputStream(file);
							final DataOutputStream dos = new DataOutputStream(os)) {
						//
						if (magic != null) {
							//
							dos.writeInt(magic.intValue());
							//
						} // if
							//
						dos.writeInt(max);
						//
					} // try
						//
					KeystoreCertificateExpiryReport.main(new String[] { "file=" + absolutePath });
					//
					try (final OutputStream os = new FileOutputStream(file);
							final DataOutputStream dos = new DataOutputStream(os)) {
						//
						if (magic != null) {
							//
							dos.writeInt(magic.intValue());
							//
						} // if
							//
						dos.writeInt(max);
						//
						dos.writeByte(1);
						//
					} // try
						//
					KeystoreCertificateExpiryReport.main(new String[] { "file=" + absolutePath });
					//
					try (final OutputStream os = new FileOutputStream(file);
							final DataOutputStream dos = new DataOutputStream(os)) {
						//
						if (magic != null) {
							//
							dos.writeInt(magic.intValue());
							//
						} // if
							//
						dos.writeInt(max);
						//
						dos.writeInt(0);
						//
					} // try
						//
					KeystoreCertificateExpiryReport.main(new String[] { "file=" + absolutePath });
					//
				} // for
					//
			} // if
				//
		} finally {
			//
			FileUtils.deleteQuietly(file);
			//
		} // try
			//
	}

	private static boolean isStatic(final Member instance) throws Throwable {
		try {
			final Object obj = invoke(METHOD_IS_STATIC, null, instance);
			if (obj instanceof Boolean) {
				return ((Boolean) obj).booleanValue();
			}
			throw new Throwable(getName(getClass(obj)));
		} catch (final InvocationTargetException e) {
			throw e.getTargetException();
		}
	}

	private static String getAbsolutePath(final File instance) throws Throwable {
		try {
			final Object obj = invoke(METHOD_GET_ABSOLUTE_PATH, null, instance);
			if (obj == null) {
				return null;
			} else if (obj instanceof String) {
				return (String) obj;
			}
			throw new Throwable(getName(getClass(obj)));
		} catch (final InvocationTargetException e) {
			throw e.getTargetException();
		}
	}

	private static Field getDeclaredField(final Class<?> instance, final String name) throws NoSuchFieldException {
		return instance != null ? instance.getDeclaredField(name) : null;
	}

	private static String nextAlphabetic(final RandomStringUtils instance, final int count) {
		return instance != null ? instance.nextAlphabetic(count) : null;
	}

	@Test
	private void testNull() throws Throwable {
		//
		final Method[] ms = KeystoreCertificateExpiryReport.class.getDeclaredMethods();
		//
		Method m = null;
		//
		Object result = null;
		//
		Collection<Object> collection = null;
		//
		Class<?>[] parameterTypes = null;
		//
		Class<?> parameterType = null;
		//
		String toString, name = null;
		//
		Object[] os = null;
		//
		for (int i = 0; ms != null && i < ms.length; i++) {
			//
			if ((m = ArrayUtils.get(ms, i)) == null || m.isSynthetic()
					|| (parameterTypes = getParameterTypes(m)) == null) {
				//
				continue;
				//
			} // if
				//
			clear(collection = ObjectUtils.getIfNull(collection, ArrayList::new));
			//
			for (int j = 0; j < parameterTypes.length; j++) {
				//
				if (Objects.equals(parameterType = ArrayUtils.get(parameterTypes, j), Integer.TYPE)) {
					//
					add(collection, Integer.valueOf(0));
					//
				} else if (Objects.equals(parameterType, Character.TYPE)) {
					//
					add(collection, Character.valueOf(' '));
					//
				} else if (Objects.equals(parameterType, Boolean.TYPE)) {
					//
					add(collection, Boolean.TRUE);
					//
				} else if (Objects.equals(parameterType, Short.TYPE)) {
					//
					add(collection, Short.valueOf((short) 0));
					//
				} else if (Objects.equals(parameterType, boolean[].class)) {
					//
					add(collection, new boolean[] {});
					//
				} else {
					//
					add(collection, null);
					//
				} // if
					//
			} // for
				//
			os = toArray(collection);
			//
			result = isStatic(m) ? Narcissus.invokeStaticMethod(m, os) : Narcissus.invokeMethod(instance, m, os);
			//
			toString = Objects.toString(m);
			//
			if (contains(Arrays.asList(Integer.TYPE, Boolean.TYPE), getReturnType(m))
					|| Boolean.logicalAnd(Objects.equals(name = getName(m), "min"),
							Arrays.equals(parameterTypes, new Class<?>[] { Stream.class, Comparator.class }))
					|| Boolean.logicalAnd(Objects.equals(name, "createTableCellRenderer"),
							Arrays.equals(parameterTypes, new Class<?>[] { TableCellRenderer.class }))
					|| Boolean.logicalAnd(Objects.equals(name, "patternChars"), getParameterCount(m) == 0)) {
				//
				Assert.assertNotNull(result, toString);
				//
			} else {
				//
				Assert.assertNull(result, toString);
				//
			} // if
				//
		} // for
			//
	}

	@Test
	private void testNotNull() throws Throwable {
		//
		final Method[] ms = KeystoreCertificateExpiryReport.class.getDeclaredMethods();
		//
		Method m = null;
		//
		Object result = null;
		//
		Collection<Object> collection = null;
		//
		Class<?>[] parameterTypes = null;
		//
		Class<?> parameterType = null;
		//
		String toString, name = null;
		//
		Object[] os = null;
		//
		for (int i = 0; ms != null && i < ms.length; i++) {
			//
			if ((m = ArrayUtils.get(ms, i)) == null || m.isSynthetic()
					|| (parameterTypes = getParameterTypes(m)) == null) {
				//
				continue;
				//
			} // if
				//
			clear(collection = ObjectUtils.getIfNull(collection, ArrayList::new));
			//
			for (int j = 0; j < parameterTypes.length; j++) {
				//
				if ((parameterType = ArrayUtils.get(parameterTypes, j)) != null && parameterType.isArray()) {
					//
					add(collection, Array.newInstance(parameterType.getComponentType(), 0));
					//
				} else if (parameterType != null && parameterType.isInterface()) {
					//
					if ((ih = ObjectUtils.getIfNull(ih, IH::new)) != null) {
						//
						final List<Field> fs = FieldUtils.getAllFieldsList(getClass(ih));
						//
						Field f = null;
						//
						Class<?> type = null;
						//
						for (int k = 0; k < IterableUtils.size(fs); k++) {
							//
							if ((f = IterableUtils.get(fs, k)) == null) {
								//
								continue;
								//
							} // if
								//
							if (Objects.equals(type = f.getType(), Boolean.class)) {
								//
								Narcissus.setField(ih, f, Boolean.TRUE);
								//
							} else if (Objects.equals(type, Integer.class)) {
								//
								Narcissus.setField(ih, f, Integer.valueOf(0));
								//
							} // if
								//
						} // for
							//
					} // if
						//
					add(collection, Reflection.newProxy(parameterType, ih = ObjectUtils.getIfNull(ih, IH::new)));
					//
				} else if (Objects.equals(parameterType, Class.class)) {
					//
					add(collection, Class.class);
					//
				} else if (Objects.equals(parameterType, DateFormat.class)) {
					//
					add(collection, Narcissus.allocateInstance(SimpleDateFormat.class));
					//
				} else if (Objects.equals(parameterType, X509Certificate.class)) {
					//
					add(collection, Narcissus.allocateInstance(Class.forName("sun.security.x509.X509CertImpl")));
					//
				} else if (Objects.equals(parameterType, InputStream.class)) {
					//
					add(collection, Narcissus.allocateInstance(ByteArrayInputStream.class));
					//
				} else if (Objects.equals(parameterType, Number.class)) {
					//
					add(collection, Narcissus.allocateInstance(Integer.class));
					//
				} else if (Objects.equals(parameterType, Integer.TYPE)) {
					//
					add(collection, Integer.valueOf(0));
					//
				} else if (Objects.equals(parameterType, Character.TYPE)) {
					//
					add(collection, Character.valueOf(' '));
					//
				} else if (Objects.equals(parameterType, Boolean.TYPE)) {
					//
					add(collection, Boolean.TRUE);
					//
				} else if (Objects.equals(parameterType, Short.TYPE)) {
					//
					add(collection, Short.valueOf((short) 0));
					//
				} else if (Objects.equals(parameterType, Executable.class)) {
					//
					add(collection, Narcissus.allocateInstance(Method.class));
					//
				} else if (contains(Arrays.asList(JTextComponent.class, Component.class, JComponent.class),
						parameterType)) {
					//
					add(collection, Narcissus.allocateInstance(JTextField.class));
					//
				} else if (Objects.equals(parameterType, ZoneId.class)) {
					//
					add(collection, Narcissus.allocateInstance(getClass(ZoneId.systemDefault())));
					//
				} else if (Objects.equals(parameterType, AbstractButton.class)) {
					//
					add(collection, Narcissus.allocateInstance(JButton.class));
					//
				} else if (Objects.equals(parameterType, Toolkit.class)) {
					//
					add(collection, Narcissus.allocateInstance(getClass(Toolkit.getDefaultToolkit())));
					//
				} else if (Objects.equals(parameterType, OutputStream.class)) {
					//
					add(collection, Narcissus.allocateInstance(ByteArrayOutputStream.class));
					//
				} else {
					//
					add(collection, Narcissus.allocateInstance(parameterType));
					//
				} // if
					//
			} // for
				//
			os = toArray(collection);
			//
			result = isStatic(m) ? Narcissus.invokeStaticMethod(m, os) : Narcissus.invokeMethod(instance, m, os);
			//
			toString = Objects.toString(m);
			//
			if (Boolean.logicalAnd(Objects.equals(name = getName(m), "getSystemClipboard"),
					Arrays.equals(parameterTypes, new Class<?>[] { Toolkit.class }))) {
				//
				if (GraphicsEnvironment.isHeadless()) {
					//
					Assert.assertNull(result, toString);
					//
				} else {
					//
					Assert.assertNotNull(result, toString);
					//
				} // if
					//
				continue;
				//
			} // if
				//
			if (contains(Arrays.asList(Integer.TYPE, Boolean.TYPE), getReturnType(m))
					|| Boolean.logicalAnd(Objects.equals(name, "getClass"),
							Arrays.equals(parameterTypes, new Class<?>[] { Object.class }))
					|| Boolean.logicalAnd(Objects.equals(name, "filter"),
							Arrays.equals(parameterTypes, new Class<?>[] { Stream.class, Predicate.class }))
					|| Boolean.logicalAnd(Objects.equals(name, "sorted"),
							Arrays.equals(parameterTypes, new Class<?>[] { Stream.class }))
					|| Boolean.logicalAnd(Objects.equals(name, "getName"),
							Arrays.equals(parameterTypes, new Class<?>[] { Class.class }))
					|| Boolean.logicalAnd(Objects.equals(name, "replace"),
							Arrays.equals(parameterTypes,
									new Class<?>[] { String.class, Character.TYPE, Character.TYPE }))
					|| Boolean.logicalAnd(Objects.equals(name, "transformKey"), Arrays.equals(parameterTypes,
							new Class<?>[] { Multimap.class }))
					|| Boolean
							.logicalAnd(
									Objects.equals(name, "append"), Boolean
											.logicalOr(
													Boolean.logicalOr(
															Arrays.equals(parameterTypes,
																	new Class<?>[] { StringBuilder.class,
																			String.class }),
															Arrays.equals(parameterTypes,
																	new Class<?>[] { StringBuilder.class,
																			Object.class })),
													Arrays.equals(parameterTypes,
															new Class<?>[] { StringBuilder.class, Character.TYPE })))
					|| Boolean.logicalAnd(Objects.equals(name, "toString"),
							Arrays.equals(parameterTypes, new Class<?>[] { Object.class }))
					|| Boolean.logicalAnd(Objects.equals(name, "getFieldsByNames"),
							Arrays.equals(parameterTypes, new Class<?>[] { Class.class, Iterable.class }))
					|| Boolean.logicalAnd(Objects.equals(name, "patternChars"), getParameterCount(m) == 0)
					|| Boolean.logicalAnd(Objects.equals(name, "getDeclaredMethods"),
							Arrays.equals(parameterTypes, new Class<?>[] { Class.class }))
					|| Boolean.logicalAnd(Objects.equals(name, "getDeclaredConstructors"),
							Arrays.equals(parameterTypes, new Class<?>[] { Class.class }))
					|| Boolean.logicalAnd(Objects.equals(name, "toInstant"),
							Arrays.equals(parameterTypes, new Class<?>[] { Date.class }))
					|| Boolean.logicalAnd(Objects.equals(name, "createTableCellRenderer"),
							Arrays.equals(parameterTypes, new Class<?>[] { TableCellRenderer.class }))) {
				//
				Assert.assertNotNull(result, toString);
				//
			} else {
				//
				Assert.assertNull(result, toString);
				//
			} // if
				//
		} // for
			//
	}

	private static int getParameterCount(final Executable instance) throws Throwable {
		try {
			final Object obj = invoke(METHOD_GET_PARAMETER_COUNT, null, instance);
			if (obj instanceof Integer) {
				return ((Integer) obj).intValue();
			}
			throw new Throwable(getName(getClass(obj)));
		} catch (final InvocationTargetException e) {
			throw e.getTargetException();
		}
	}

	private static String getName(final Member instance) throws Throwable {
		try {
			final Object obj = invoke(METHOD_GET_NAME_MEMBER, null, instance);
			if (obj == null) {
				return null;
			} else if (obj instanceof String) {
				return (String) obj;
			}
			throw new Throwable(getName(getClass(obj)));
		} catch (final InvocationTargetException e) {
			throw e.getTargetException();
		}
	}

	private static String getName(final Class<?> instance) throws Throwable {
		try {
			final Object obj = invoke(METHOD_GET_NAME_CLASS, null, instance);
			if (obj == null) {
				return null;
			} else if (obj instanceof String) {
				return (String) obj;
			}
			throw new Throwable(getName(getClass(obj)));
		} catch (final InvocationTargetException e) {
			throw e.getTargetException();
		}
	}

	private static Object invoke(final Method method, final Object instance, final Object... args)
			throws IllegalAccessException, InvocationTargetException {
		return method != null && method.getDeclaringClass() != null ? method.invoke(instance, args) : null;
	}

	private static Class<?> getClass(final Object instance) throws Throwable {
		try {
			final Object obj = invoke(METHOD_GET_CLASS, null, instance);
			if (obj == null) {
				return null;
			} else if (obj instanceof Class) {
				return (Class<?>) obj;
			}
			throw new Throwable(getName(getClass(obj)));
		} catch (final InvocationTargetException e) {
			throw e.getTargetException();
		}
	}

	private static <E> void add(final Collection<E> instance, final E item) throws Throwable {
		try {
			invoke(METHOD_ADD, null, instance, item);
		} catch (final InvocationTargetException e) {
			throw e.getTargetException();
		}
	}

	private static Class<?>[] getParameterTypes(final Executable instance) throws Throwable {
		try {
			final Object obj = invoke(METHOD_GET_PARAMETER_TYPES, null, instance);
			if (obj == null) {
				return null;
			} else if (obj instanceof Class<?>[]) {
				return (Class<?>[]) obj;
			}
			throw new Throwable(getName(getClass(obj)));
		} catch (final InvocationTargetException e) {
			throw e.getTargetException();
		}
	}

	private static void clear(final Collection<?> instance) {
		if (instance != null) {
			instance.clear();
		}
	}

	private static boolean contains(final Collection<?> instance, final Object item) throws Throwable {
		try {
			final Object obj = invoke(METHOD_CONTAINS, null, instance, item);
			if (obj instanceof Boolean) {
				return ((Boolean) obj).booleanValue();
			}
			throw new Throwable(getName(getClass(obj)));
		} catch (final InvocationTargetException e) {
			throw e.getTargetException();
		}
	}

	private static Object[] toArray(final Collection<?> instance) {
		return instance != null ? instance.toArray() : null;
	}

	@Test
	private void testToMap() throws Throwable {
		//
		Assert.assertEquals(invoke(METHOD_TO_MAP, null, (Object) new String[] { "=" }),
				Collections.singletonMap("", ""));
		//
		Assert.assertEquals(invoke(METHOD_TO_MAP, null, (Object) new String[] { "==" }),
				Collections.singletonMap("", "="));
		//
		Assert.assertEquals(invoke(METHOD_TO_MAP, null, (Object) new String[] { " =" }),
				Collections.singletonMap(" ", ""));
		//
		Assert.assertEquals(invoke(METHOD_TO_MAP, null, (Object) new String[] { " ==" }),
				Collections.singletonMap(" ", "="));
		//
		Assert.assertNull(invoke(METHOD_TO_MAP, null,
				(Object) new String[] { cast(String.class, Narcissus.allocateInstance(String.class)) }));
		//
	}

	@Test
	private void testCast() throws Throwable {
		//
		Assert.assertEquals(cast(Object.class, ""), "");
		//
	}

	private static <T> T cast(final Class<T> clz, final Object instance) throws Throwable {
		try {
			return (T) invoke(METHOD_CAST, null, clz, instance);
		} catch (final InvocationTargetException e) {
			throw e.getTargetException();
		}
	}

	@Test
	private void testToCharArray() throws IllegalAccessException, InvocationTargetException {
		//
		Assert.assertEquals(invoke(METHOD_TO_CHAR_ARRAY, null, ""), new char[] {});
		//
	}

	@Test
	private void testCollect() throws Throwable {
		//
		Assert.assertNull(collect(Stream.empty(), null));
		//
		Assert.assertNull(invoke(METHOD_COLLECT, null,
				Reflection.newProxy(Stream.class, ObjectUtils.getIfNull(ih, IH::new)), null));
		//
	}

	private static <T, R, A> R collect(final Stream<T> instance, final Collector<? super T, A, R> collector)
			throws Throwable {
		try {
			return (R) invoke(METHOD_COLLECT, null, instance, collector);
		} catch (final InvocationTargetException e) {
			throw e.getTargetException();
		}
	}

	@Test
	private void testExists() throws IllegalAccessException, InvocationTargetException {
		//
		Assert.assertEquals(invoke(METHOD_EXISTS, null, new File("a")), Boolean.FALSE);
		//
	}

	@Test
	private void testIsValidKeyStore() throws IllegalAccessException, InvocationTargetException {
		//
		Assert.assertEquals(invoke(METHOD_IS_VALID_KEY_STORE, null, new File("a"), null), Boolean.FALSE);
		//
		Assert.assertEquals(invoke(METHOD_IS_VALID_KEY_STORE, null, new File("."), null), Boolean.FALSE);
		//
		Assert.assertEquals(invoke(METHOD_IS_VALID_KEY_STORE, null, null,
				ImmutableMultimap.of(Integer.valueOf(1), Integer.valueOf(1))), Boolean.FALSE);
		//
		final Multimap<Integer, Integer> multimap = LinkedHashMultimap.create();
		//
		if (multimap != null) {
			//
			multimap.putAll(Integer.valueOf(1), Arrays.asList(Integer.valueOf(1), Integer.valueOf(2)));
			//
		} // if
			//
		Assert.assertEquals(invoke(METHOD_IS_VALID_KEY_STORE, null, null, multimap), Boolean.FALSE);
		//
	}

	@Test
	private void testMethodVisitorImpl() throws Throwable {
		//
		final Stream<Class<?>> stream = filter(
				testAndApply(Objects::nonNull, KeystoreCertificateExpiryReport.class.getDeclaredClasses(),
						Arrays::stream, null),
				x -> Objects.equals(x != null ? x.getSimpleName() : null, "MethodVisitorImpl"));
		//
		final Class<?> clz = testAndApply(x -> IterableUtils.size(x) == 1, collect(stream, Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		final Method[] ms = clz != null ? clz.getDeclaredMethods() : null;
		//
		Method m = null;
		//
		Object methodVisitorImpl = null, result = null;
		//
		Collection<Object> collection = null;
		//
		Object[] os = null;
		//
		Class<?>[] parameterTypes = null;
		//
		Class<?> parameterType = null;
		//
		String toString = null;
		//
		for (int i = 0; ms != null && i < ms.length; i++) {
			//
			if ((m = ArrayUtils.get(ms, i)) == null || m.isSynthetic()
					|| (parameterTypes = getParameterTypes(m)) == null) {
				//
				continue;
				//
			} // if
				//
			clear(collection = ObjectUtils.getIfNull(collection, ArrayList::new));
			//
			for (int j = 0; j < parameterTypes.length; j++) {
				//
				if (Objects.equals(parameterType = ArrayUtils.get(parameterTypes, j), Integer.TYPE)) {
					//
					add(collection, Integer.valueOf(0));
					//
				} else if (Objects.equals(parameterType, Character.TYPE)) {
					//
					add(collection, Character.valueOf(' '));
					//
				} else if (Objects.equals(parameterType, Boolean.TYPE)) {
					//
					add(collection, Boolean.TRUE);
					//
				} else {
					//
					add(collection, null);
					//
				} // if
					//
			} // for
				//
			os = toArray(collection);
			//
			if (isStatic(m)) {
				//
				result = Narcissus.invokeStaticMethod(m, os);
				//
			} else {
				//
				if (methodVisitorImpl == null && clz != null) {
					//
					methodVisitorImpl = Narcissus.allocateInstance(clz);
					//
				} // if
					//
				result = Narcissus.invokeMethod(methodVisitorImpl, m, os);
				//
			} // if
				//
			toString = Objects.toString(m);
			//
			if (Objects.equals(getReturnType(m), Boolean.TYPE)) {
				//
				Assert.assertNotNull(result, toString);
				//
			} else {
				//
				Assert.assertNull(result, toString);
				//
			} // if
				//
		} // for
			//
			//
	}

	private static <T> Stream<T> filter(final Stream<T> instance, final Predicate<? super T> predicate)
			throws Throwable {
		try {
			final Object obj = invoke(METHOD_FILTER, null, instance, predicate);
			if (obj == null) {
				return null;
			} else if (obj instanceof Stream) {
				return (Stream<T>) obj;
			}
			throw new Throwable(getName(getClass(obj)));
		} catch (final InvocationTargetException e) {
			throw e.getTargetException();
		}
	}

	private static <T, R, E extends Throwable> R testAndApply(final Predicate<T> predicate, final T value,
			final FailableFunction<T, R, E> functionTrue, final FailableFunction<T, R, E> functionFalse)
			throws Throwable {
		try {
			return (R) invoke(METHOD_TEST_AND_APPLY, null, predicate, value, functionTrue, functionFalse);
		} catch (final InvocationTargetException e) {
			throw e.getTargetException();
		}
	}

	@Test
	private void testAppend() throws IllegalAccessException, InvocationTargetException {
		//
		Assert.assertNotNull(
				invoke(METHOD_APPEND, null, new StringBuilder(), Narcissus.allocateInstance(String.class)));
		//
	}

	@Test
	private void testMatcher() throws Throwable {
		//
		Assert.assertNull(
				matcher(Pattern.compile("\\d"), cast(String.class, Narcissus.allocateInstance(String.class))));
		//
	}

	private static Matcher matcher(final Pattern instance, final String input) throws Throwable {
		try {
			final Object obj = invoke(METHOD_MATCHER, null, instance, input);
			if (obj == null) {
				return null;
			} else if (obj instanceof Matcher) {
				return (Matcher) obj;
			}
			throw new Throwable(getName(getClass(obj)));
		} catch (final InvocationTargetException e) {
			throw e.getTargetException();
		}
	}

	@Test
	private void testIndexOf() throws IllegalAccessException, InvocationTargetException {
		//
		Assert.assertEquals(invoke(METHOD_INDEX_OF, null, "", null), Integer.valueOf(-1));
		//
		Assert.assertEquals(invoke(METHOD_INDEX_OF, null, "", Narcissus.allocateInstance(String.class)),
				Integer.valueOf(-1));
		//
	}

	@Test
	private void testOr() throws IllegalAccessException, InvocationTargetException {
		//
		Assert.assertEquals(invoke(METHOD_OR, null, Boolean.FALSE, Boolean.TRUE, null), Boolean.TRUE);
		//
		Assert.assertEquals(invoke(METHOD_OR, null, Boolean.FALSE, Boolean.FALSE, null), Boolean.FALSE);
		//
		Assert.assertEquals(invoke(METHOD_OR, null, Boolean.FALSE, Boolean.FALSE, new boolean[] { true }),
				Boolean.TRUE);
		//
	}

	@Test
	private void testActionPerformed() throws IllegalAccessException {
		//
		if (instance == null) {
			//
			return;
			//
		} // if
			//
			// btnKeyStore
			//
		final AbstractButton btnKeyStore = new JButton();
		//
		FieldUtils.writeDeclaredField(instance, "btnKeyStore", btnKeyStore, true);
		//
		instance.actionPerformed(new ActionEvent(btnKeyStore, 0, null));
		//
		// btnCopyFile
		//
		final AbstractButton btnCopyFile = new JButton();
		//
		FieldUtils.writeDeclaredField(instance, "btnCopyFile", btnCopyFile, true);
		//
		instance.actionPerformed(new ActionEvent(btnCopyFile, 0, null));
		//
		// btnExecute
		//
		final AbstractButton btnExecute = new JButton();
		//
		FieldUtils.writeDeclaredField(instance, "btnExecute", btnExecute, true);
		//
		instance.actionPerformed(new ActionEvent(btnExecute, 0, null));
		//
		// btnCopyTable
		//
		final AbstractButton btnCopyTable = new JButton();
		//
		FieldUtils.writeDeclaredField(instance, "btnCopyTable", btnCopyTable, true);
		//
		ActionEvent actionEvent = new ActionEvent(btnCopyTable, 0, null);
		//
		instance.actionPerformed(actionEvent);
		//
		final DefaultTableModel dtm = new DefaultTableModel(new Object[] { null, null }, 1);
		//
		FieldUtils.writeDeclaredField(instance, "dtm", dtm, true);
		//
		instance.actionPerformed(actionEvent);
		//
		// btnExport
		//
		final AbstractButton btnExport = new JButton();
		//
		FieldUtils.writeDeclaredField(instance, "btnExport", btnExport, true);
		//
		instance.actionPerformed(actionEvent = new ActionEvent(btnExport, 0, null));
		//
		dtm.addRow(new Object[] { new Date() });
		//
		dtm.addRow(new Object[] { new Date() });
		//
		instance.actionPerformed(actionEvent);
		//
	}

	@Test
	private void testToLocalDate() throws IllegalAccessException, InvocationTargetException {
		//
		Assert.assertNotNull(invoke(METHOD_TO_LOCAL_DATE, null, ZonedDateTime.now()));
		//
	}

	@Test
	private void testAtZone() throws IllegalAccessException, InvocationTargetException {
		//
		final Instant instant = Instant.now();
		//
		Assert.assertNull(invoke(METHOD_AT_ZONE, null, instant, null));
		//
		Assert.assertNotNull(invoke(METHOD_AT_ZONE, null, instant, ZoneId.systemDefault()));
		//
	}

	@Test
	private void testSetText() throws IllegalAccessException, InvocationTargetException {
		//
		final JTextComponent jtc = new JTextField();
		//
		Assert.assertNull(invoke(METHOD_SET_TEXT_J_TEXT_COMPONENT, null, jtc, null));
		//
		Assert.assertNull(
				invoke(METHOD_SET_TEXT_J_TEXT_COMPONENT, null, jtc, Narcissus.allocateInstance(String.class)));
		//
		Assert.assertNull(invoke(METHOD_SET_TEXT_J_LABEL, null, new JLabel(), null));
		//
	}

	@Test
	private void testGetText() throws IllegalAccessException, InvocationTargetException {
		//
		Assert.assertNotNull(invoke(METHOD_GET_TEXT, null, new JTextField()));
		//
	}

	@Test
	private void testEndsWith() throws IllegalAccessException, InvocationTargetException {
		//
		Assert.assertEquals(invoke(METHOD_ENDS_WITH, null, "", null), Boolean.FALSE);
		//
		Assert.assertEquals(invoke(METHOD_ENDS_WITH, null, "", ""), Boolean.TRUE);
		//
		Assert.assertEquals(invoke(METHOD_ENDS_WITH, null, "", "a"), Boolean.FALSE);
		//
	}

	@Test
	private void testFind() throws Throwable {
		//
		final Pattern pattern = Pattern.compile("\\d");
		//
		Assert.assertFalse(find(matcher(pattern, "")));
		//
		Assert.assertTrue(find(matcher(pattern, "1")));
		//
	}

	private static boolean find(final Matcher instance) throws Throwable {
		try {
			final Object obj = invoke(METHOD_FIND, null, instance);
			if (obj instanceof Boolean) {
				return ((Boolean) obj).booleanValue();
			}
			throw new Throwable(getName(getClass(obj)));
		} catch (final InvocationTargetException e) {
			throw e.getTargetException();
		}
	}

	@Test
	private void testGroup() throws Throwable {
		//
		final String string = "1";
		//
		final Matcher matcher = matcher(Pattern.compile("\\d"), string);
		//
		Assert.assertNull(invoke(METHOD_GROUP, null, matcher));
		//
		Assert.assertTrue(find(matcher));
		//
		Assert.assertEquals(invoke(METHOD_GROUP, null, matcher), string);
		//
	}

	@Test
	private void testGetAsBooleanAndGet() throws IllegalAccessException, InvocationTargetException {
		//
		if ((ih = ObjectUtils.getIfNull(ih, IH::new)) != null) {
			//
			ih.getAsBoolean = Boolean.FALSE;
			//
		} // if
			//
		Assert.assertNull(
				invoke(METHOD_GET_AS_BOOLEAN_AND_GET, null, Reflection.newProxy(BooleanSupplier.class, ih), null));
		//
	}

	@Test
	private void testIsAssignableFrom() throws IllegalAccessException, InvocationTargetException {
		//
		Assert.assertEquals(invoke(METHOD_IS_ASSIGNABLE_FROM, null, Object.class, null), Boolean.FALSE);
		//
	}

	@Test
	private void testAddRow() throws IllegalAccessException, InvocationTargetException {
		//
		Assert.assertNull(invoke(METHOD_ADD_ROW, null, new DefaultTableModel(), null));
		//
	}

	@Test
	private void testRemoveRow() throws IllegalAccessException, InvocationTargetException {
		//
		final DefaultTableModel dtm = new DefaultTableModel();
		//
		Assert.assertNull(invoke(METHOD_REMOVE_ROW, null, dtm, 0));
		//
		dtm.addRow(new Object[] {});
		//
		Assert.assertNull(invoke(METHOD_REMOVE_ROW, null, dtm, 0));
		//
	}

	@Test
	private void testSetDate() throws IllegalAccessException, InvocationTargetException {
		//
		Assert.assertNull(invoke(METHOD_SET_DATE, null, new DatePicker(), null));
		//
	}

	@Test
	void testChangedUpdate() throws IllegalAccessException {
		//
		if (instance == null) {
			//
			return;
			//
		} // if
			//
		FieldUtils.writeDeclaredField(instance, "jtcPassword", new JTextField(), true);
		//
		instance.changedUpdate(documentEvent);
		//
		if (ih != null) {
			//
			ih.document = new PlainDocument();
			//
		} // if
			//
		instance.changedUpdate(documentEvent);
		//
	}

	@Test
	void testInsertUpdate() throws IllegalAccessException {
		//
		if (instance == null) {
			//
			return;
			//
		} // if
			//
		FieldUtils.writeDeclaredField(instance, "jtcPassword", new JTextField(), true);
		//
		instance.insertUpdate(documentEvent);
		//
		if (ih != null) {
			//
			ih.document = new PlainDocument();
			//
		} // if
			//
		instance.insertUpdate(documentEvent);
		//
	}

	@Test
	void testRemoveUpdate() throws IllegalAccessException {
		//
		if (instance == null) {
			//
			return;
			//
		} // if
			//
		FieldUtils.writeDeclaredField(instance, "jtcPassword", new JTextField(), true);
		//
		instance.removeUpdate(documentEvent);
		//
		if (ih != null) {
			//
			ih.document = new PlainDocument();
			//
		} // if
			//
		instance.removeUpdate(documentEvent);
		//
	}

	@Test
	private void testWrite() throws IllegalAccessException, InvocationTargetException, IOException {
		//
		try (final Workbook wb = new XSSFWorkbook(); final OutputStream os = new ByteArrayOutputStream()) {
			//
			Assert.assertNull(invoke(METHOD_WRITE, null, wb, os));
			//
		} // try
			//
	}

	@Test
	private void testCreateTableCellRenderer() throws Throwable {
		//
		final TableCellRenderer tcr = cast(TableCellRenderer.class,
				invoke(METHOD_CREATE_TABLE_CELL_RENDERER, null, (Object) null));
		//
		if (tcr == null) {
			//
			return;
			//
		} // if
			//
		Assert.assertNull(tcr.getTableCellRendererComponent(null, null, false, false, 0, 0));
		//
		new FailableStream<>(FieldUtils.getAllFieldsList(getClass(tcr)).stream()).forEach(f -> {
			//
			if (f != null && f.getType() != null && f.getType().isInterface()) {
				//
				Narcissus.setField(tcr, f, Reflection.newProxy(f.getType(), ObjectUtils.getIfNull(ih, IH::new)));
				//
			} // if
				//
		});
		//
		Assert.assertNull(tcr.getTableCellRendererComponent(null, new Date(), false, false, 0, 0));
		//
	}

}