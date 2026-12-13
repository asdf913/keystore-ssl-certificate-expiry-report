package org.apache.commons.lang3;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.ClipboardOwner;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.lang.reflect.Constructor;
import java.lang.reflect.Executable;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Member;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.nio.CharBuffer;
import java.nio.file.FileSystems;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.text.DateFormat;
import java.text.DateFormatSymbols;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.chrono.ChronoZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Enumeration;
import java.util.EventObject;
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
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntUnaryOperator;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableModel;
import javax.swing.text.Document;
import javax.swing.text.JTextComponent;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.commons.lang3.function.FailableFunction;
import org.apache.commons.lang3.function.FailableRunnable;
import org.apache.commons.lang3.function.FailableSupplier;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.commons.lang3.tuple.Triple;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.javatuples.Quartet;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.github.lgooddatepicker.components.DatePicker;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.Multimaps;
import com.sun.jna.platform.win32.Kernel32Util;

import io.github.toolfactory.narcissus.Narcissus;
import net.miginfocom.swing.MigLayout;

public class KeystoreCertificateExpiryReport extends JPanel implements ActionListener, DocumentListener {

	private static final long serialVersionUID = 4745631769224952488L;

	private static final Logger LOG = LoggerFactory.getLogger(KeystoreCertificateExpiryReport.class);

	private static final String VALUE = "value";

	private static final String PARENT_PATTERN = "parentPattern";

	private static final String OBJECT_LOCK = "objectLock";

	private static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";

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

	@Target(ElementType.FIELD)
	@Retention(RetentionPolicy.RUNTIME)
	private @interface Note {
		String value();
	}

	private static class MethodVisitorImpl extends MethodVisitor {

		private boolean athrowFound = false;

		private boolean dataInputStreamReadIntFound = false;

		private Multimap<Integer, Integer> multimap = null;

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
				final Stream<Field> stream = filter(
						testAndApply(Objects::nonNull, Opcodes.class.getDeclaredFields(), Arrays::stream, null),
						f -> Boolean.logicalAnd(startsWith(getName(f), "ICONST_"),
								Objects.equals(getType(f), Integer.TYPE)));
				//
				final Map<Integer, String> map = collect(
						map(stream, f -> Pair.of(Narcissus.getStaticIntField(f), getName(f))), Collectors.toMap(
								KeystoreCertificateExpiryReport::getKey, KeystoreCertificateExpiryReport::getValue));
				//
				final Matcher matcher = matcher(Pattern.compile("\\d+"),
						MapUtils.getObject(map, Integer.valueOf(opcode)));
				//
				if (matcher != null && matcher.find()) {
					//
					put(multimap = ObjectUtils.getIfNull(multimap, LinkedHashMultimap::create),
							Integer.valueOf(varIndex),
							testAndApply(NumberUtils::isDigits, matcher.group(), Integer::valueOf, null));
					//
				} // if
					//
			} // if
				//
		}

		private static <T, R> Stream<R> map(final Stream<T> instance, final Function<? super T, ? extends R> mapper) {
			return instance != null ? instance.map(mapper) : null;
		}

		private static boolean startsWith(final String instance, final String prefix) {
			return instance != null && instance.startsWith(prefix);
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
		public void visitMethodInsn(final int opcode, final String owner, final String name, final String descriptor,
				final boolean isInterface) {
			//
			if (!dataInputStreamReadIntFound && Objects.equals(owner, "java/io/DataInputStream")
					&& Objects.equals(name, "readInt")) {
				//
				dataInputStreamReadIntFound = true;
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

	@Note("Key Store")
	private JTextComponent jtcKeyStore = null;

	@Note("Password")
	private JTextComponent jtcPassword = null;

	private JTextComponent jtcFile = null;

	private DatePicker datePicker = null;

	@Note("Key Store")
	private AbstractButton btnKeyStore = null;

	@Note("Execute")
	private AbstractButton btnExecute = null;

	@Note("Copy")
	private AbstractButton btnCopyTable = null;

	@Note("Copy")
	private AbstractButton btnCopyFile = null;

	private AbstractButton btnExport = null;

	private DefaultTableModel dtm = null;

	private transient Border border = null;

	private transient Document documentPassword = null;

	public static void main(final String[] args) throws Throwable {
		//
		final Map<String, String> map = toMap(args);
		//
		if (Boolean.logicalOr(isGui(), Objects.equals(MapUtils.getObject(map, "gui"), "true"))) {
			//
			final KeystoreCertificateExpiryReport instance = new KeystoreCertificateExpiryReport();
			//
			instance.setLayout(new MigLayout());
			//
			add(instance, new JLabel("Key Store"));
			//
			final String growx = "growx";
			//
			final int span = 3;
			//
			instance.add(instance.jtcKeyStore = new JTextField(), String.format("span %1$s,%2$s", span, growx));
			//
			final String wrap = "wrap";
			//
			instance.add(instance.btnKeyStore = new JButton("Select"), wrap);
			//
			add(instance, new JLabel("Password"));
			//
			instance.add(instance.jtcPassword = new JPasswordField(),
					String.format("span %1$s,%2$s,%3$s", span, growx, wrap));
			//
			addDocumentListener(instance.documentPassword = instance.jtcPassword.getDocument(), instance);
			//
			add(instance, new JLabel("Date"));
			//
			instance.add(instance.datePicker = new DatePicker(), String.format("span %1$s,%2$s", span, wrap));
			//
			add(instance, new JLabel());
			//
			instance.add(instance.btnExecute = new JButton("Execute"), String.format("span %1$s,%2$s", span - 1, wrap));
			//
			add(instance, new JLabel());
			//
			final JTable jTable = new JTable(
					instance.dtm = new DefaultTableModel(new Object[] { "Name", "Expiry Date" }, 0));
			//
			setCellRenderer(jTable.getColumn("Expiry Date"),
					createTableCellRenderer(jTable.getDefaultRenderer(Object.class)));
			//
			instance.add(new JScrollPane(jTable), String.format("span %1$s,%2$s", span, wrap));
			//
			add(instance, new JLabel());
			//
			add(instance, instance.btnCopyTable = new JButton("Copy"));
			//
			setEnabled(instance.btnCopyTable, false);
			//
			instance.add(instance.btnExport = new JButton("Export"), wrap);
			//
			setEnabled(instance.btnExport, false);
			//
			add(instance, new JLabel("Report"));
			//
			instance.add(instance.jtcFile = new JTextField(), String.format("span %1$s,%2$s", span, growx));
			//
			instance.jtcFile.setEditable(false);
			//
			add(instance, instance.btnCopyFile = new JButton("Copy"));
			//
			setEnabled(instance.btnCopyFile, false);
			//
			forEach(filter(map(
					filter(stream(
							testAndApply(Objects::nonNull, getClass(instance), FieldUtils::getAllFieldsList, null)),
							f -> isAssignableFrom(getType(f), AbstractButton.class)),
					f -> cast(AbstractButton.class, testAndApply((a, b) -> isStatic(b), instance, f,
							(a, b) -> Narcissus.getStaticField(b), Narcissus::getField))),
					Objects::nonNull), x -> addActionListener(x, instance));
			//
			final JFrame jFrame = getAsBooleanAndGet(() -> !GraphicsEnvironment.isHeadless(), JFrame::new);
			//
			if (jFrame != null) {
				//
				jFrame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
				//
			} // if
				//
			add(jFrame, instance);
			//
			pack(jFrame);
			//
			testAndRun(!isTestMode(), () -> setVisible(jFrame, true));
			//
			return;
			//
		} // if
			//
		final File file = testAndApplyOrGet(Objects::nonNull,
				testAndApply(Objects::nonNull, MapUtils.getObject(map, "file"), File::new, null),
				FailableFunction.identity(), () -> new File(System.getProperty("java.home"),
						String.join(File.separator, "lib", "security", "cacerts")));
		//
		if (!checkFile(file)) {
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
			final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			//
			sdf.setLenient(false);
			//
			final String string = MapUtils.getObject(map, "date");
			//
			if (!checkDate(sdf, string)) {
				//
				info(LOG, "Please pass a valid date");
				//
				return;
				//
			} // if
				//
			date = sdf.parse(string);
			//
		} // if
			//
		final DateFormat df = new SimpleDateFormat(DATE_FORMAT);
		//
		info(LOG, "date={}", format(df, date = ObjectUtils.getIfNull(date, Date::new)));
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
			X509Certificate x509Certificate = null;
			//
			Map<String, X509Certificate> x509CertificateMap = null;
			//
			while (hasMoreElements(aliases)) {
				//
				if (DateUtils
						.truncatedCompareTo(
								getNotAfter(x509Certificate = cast(X509Certificate.class,
										getCertificate(keyStore, alias = nextElement(aliases)))),
								date, Calendar.DATE) <= 0) {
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

	private static TableCellRenderer createTableCellRenderer(final TableCellRenderer instance) {
		//
		return (table, value, isSelected, hasFocus, row, column) -> {
			//
			final Component component = instance != null
					? instance.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column)
					: null;
			//
			final JLabel jLabel = cast(JLabel.class, component);
			//
			final Date date = cast(Date.class, value);
			//
			if (date != null) {
				//
				setText(jLabel, new SimpleDateFormat(DATE_FORMAT).format(date));
				//
			} // if
				//
			return component;
			//
		};
		//
	}

	private static void setCellRenderer(final TableColumn instance, final TableCellRenderer tableCellRenderer) {
		if (instance != null) {
			instance.setCellRenderer(tableCellRenderer);
		}
	}

	private static void setText(final JLabel instance, final String text) {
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
						x -> Objects.equals(getName(x), OBJECT_LOCK)), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		if (field == null || Narcissus.getField(instance, field) != null) {
			//
			instance.setText(text);
			//
		} // if
			//
	}

	private static void setEnabled(final Component instance, final boolean enabled) {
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
						x -> Objects.equals(getName(x), "appContext")), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		if (field == null || Narcissus.getField(instance, field) != null) {
			//
			instance.setEnabled(enabled);
			//
		} // if
			//
	}

	private static void addDocumentListener(final Document instance, final DocumentListener documentListener) {
		if (instance != null) {
			instance.addDocumentListener(documentListener);
		}
	}

	private static boolean isAssignableFrom(final Class<?> a, final Class<?> b) {
		return a != null && b != null && a.isAssignableFrom(b);
	}

	private static void addActionListener(final AbstractButton instance, final ActionListener actionListener) {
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
						x -> Objects.equals(getName(x), "listenerList")), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		if (field == null || Narcissus.getField(instance, field) != null) {
			//
			instance.addActionListener(actionListener);
			//
		} // if
			//
	}

	private static <E extends Throwable> void testAndRun(final boolean condition, final FailableRunnable<E> runnable)
			throws E {
		if (condition && runnable != null) {
			runnable.run();
		}
	}

	private static void add(final Container instance, final Component comp) {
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
						x -> Objects.equals(getName(x), "component")), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		if (field == null || Narcissus.getField(instance, field) != null) {
			//
			instance.add(comp);
			//
		} // if
			//
	}

	private static void pack(final Window instance) {
		//
		if (instance == null || GraphicsEnvironment.isHeadless()) {
			//
			return;
			//
		} // if
			//
		final Field field = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(FieldUtils.getAllFieldsList(getClass(instance)).stream(),
						f -> Objects.equals(getName(f), OBJECT_LOCK)), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		if (field == null || Narcissus.getField(instance, field) != null) {
			//
			instance.pack();
			//
		} // if
			//
	}

	private static void setVisible(final Component instnace, final boolean visible) {
		if (instnace != null) {
			instnace.setVisible(visible);
		}
	}

	private static <T> T getAsBooleanAndGet(final BooleanSupplier booleanSupplier, final Supplier<T> supplier) {
		return getAsBoolean(booleanSupplier) ? get(supplier) : null;
	}

	private static boolean getAsBoolean(final BooleanSupplier instance) {
		return instance != null && instance.getAsBoolean();
	}

	private static <T> T get(final Supplier<T> instance) {
		return instance != null ? instance.get() : null;
	}

	@Override
	public void actionPerformed(final ActionEvent evt) {
		//
		final Object source = getSource(evt);
		//
		if (Objects.equals(source, btnExecute)) {
			//
			final int rowCount = getRowCount(dtm);
			//
			forEach(map(IntStream.range(0, rowCount), i -> rowCount - i), i -> removeRow(dtm, i));
			//
			File file = testAndApply(Objects::nonNull, getText(jtcKeyStore), File::new, null);
			//
			if (!isFile(file) && isFile(file = new File(System.getProperty("java.home"),
					String.join(File.separator, "lib", "security", "cacerts")))) {
				//
				setText(jtcKeyStore, getAbsolutePath(file));
				//
			} // if
				//
			try (final InputStream is = testAndApply(x -> isFile(x), file, FileInputStream::new, null)) {
				//
				final KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
				//
				setBorder(jtcPassword, border = ObjectUtils.getIfNull(border, getBorder(jtcPassword)));
				//
				setText(jtcFile, null);
				//
				load(keyStore, is, toCharArray(getText(jtcPassword)));
				//
				final Enumeration<String> aliases = aliases(keyStore);
				//
				String alias = null;
				//
				X509Certificate x509Certificate = null;
				//
				Map<String, X509Certificate> x509CertificateMap = null;
				//
				Date date = testAndApply(Objects::nonNull,
						toInstant(atStartOfDay(getDate(datePicker), ZoneId.systemDefault())), Date::from, null);
				//
				while (hasMoreElements(aliases)) {
					//
					if (DateUtils.truncatedCompareTo(
							getNotAfter(x509Certificate = cast(X509Certificate.class,
									getCertificate(keyStore, alias = nextElement(aliases)))),
							date = ObjectUtils.getIfNull(date, Date::new), Calendar.DATE) <= 0) {
						//
						put(x509CertificateMap = ObjectUtils.getIfNull(x509CertificateMap, LinkedHashMap::new), alias,
								x509Certificate);
						//
					} // if
						//
				} // while
					//
				setDate(datePicker, toLocalDate(atZone(toInstant(date), ZoneId.systemDefault())));
				//
				forEach(entrySet(x509CertificateMap),
						x -> addRow(dtm, new Object[] { getKey(x), getNotAfter(getValue(x)) }));
				//
				final boolean enabled = getRowCount(dtm) > 0;
				//
				setEnabled(btnCopyTable, enabled);
				//
				setEnabled(btnExport, enabled);
				//
				setEnabled(btnCopyFile, enabled);
				//
			} catch (final IOException | KeyStoreException | NoSuchAlgorithmException | CertificateException e) {
				//
				setEnabled(btnCopyTable, false);
				//
				setEnabled(btnExport, false);
				//
				setEnabled(btnCopyFile, false);
				//
				final String rootCauseMessage = getMessage(ExceptionUtils.getRootCause(e));
				//
				if (Objects.equals(rootCauseMessage, "Password verification failed")) {
					//
					border = ObjectUtils.getIfNull(border, getBorder(jtcPassword));
					//
					setBorder(jtcPassword, BorderFactory.createLineBorder(Color.RED, 1));
					//
					JOptionPane.showMessageDialog(null, rootCauseMessage);
					//
				} else {
					//
					error(LOG, getMessage(e), e);
					//
				} // if
					//
			} // try
				//
			return;
			//
		} // if
			//
		actionPerformed(this, source);
		//
	}

	private static void setCellValue(final Cell instance, final Date value) {
		if (instance != null) {
			instance.setCellValue(value);
		}
	}

	private static void setCellValue(final Cell instance, final String value) {
		if (instance != null) {
			instance.setCellValue(value);
		}
	}

	private static void setCellStyle(final Cell instance, final CellStyle style) {
		if (instance != null) {
			instance.setCellStyle(style);
		}
	}

	private static CellStyle createCellStyle(final Workbook instance) {
		return instance != null ? instance.createCellStyle() : null;
	}

	private static CreationHelper getCreationHelper(final Workbook instance) {
		return instance != null ? instance.getCreationHelper() : null;
	}

	private static DataFormat createDataFormat(final CreationHelper instance) {
		return instance != null ? instance.createDataFormat() : null;
	}

	private static void setDataFormat(final CellStyle instance, final short fmt) {
		if (instance != null) {
			instance.setDataFormat(fmt);
		}
	}

	private static void autoSizeColumn(final Sheet sheet) {
		//
		int physicalNumberOfCells = 0;
		//
		for (int i = 0; i < getPhysicalNumberOfRows(sheet); i++) {
			//
			physicalNumberOfCells = Math.max(physicalNumberOfCells, getPhysicalNumberOfCells(getRow(sheet, i)));
			//
		} // for
			//
		for (int i = 0; i < physicalNumberOfCells; i++) {
			//
			autoSizeColumn(sheet, i);
			//
		} // for
			//
	}

	private static void write(final Workbook instance, final OutputStream stream) throws IOException {
		//
		if (instance != null && (Proxy.isProxyClass(getClass(instance)) || stream != null)) {
			//
			instance.write(stream);
			//
		} // if
			//
	}

	private static Row createRow(final Sheet instance, final int index) {
		return instance != null ? instance.createRow(index) : null;
	}

	private static Cell createCell(final Row instance, final int column) {
		return instance != null ? instance.createCell(column) : null;
	}

	private static Row getRow(final Sheet instance, final int rownum) {
		return instance != null ? instance.getRow(rownum) : null;
	}

	private static int getPhysicalNumberOfRows(final Sheet instance) {
		return instance != null ? instance.getPhysicalNumberOfRows() : 0;
	}

	private static int getPhysicalNumberOfCells(final Row instance) {
		return instance != null ? instance.getPhysicalNumberOfCells() : 0;
	}

	private static void autoSizeColumn(final Sheet instance, final int index) {
		if (instance != null) {
			instance.autoSizeColumn(index);
		}
	}

	private static void actionPerformed(final KeystoreCertificateExpiryReport instance, final Object source) {
		//
		if (instance == null) {
			//
			return;
			//
		} // if
			//
		if (Objects.equals(source, instance.btnKeyStore)) {
			//
			final JFileChooser jfc = new JFileChooser(".");
			//
			testAndRun(
					testAndGetAsBoolean(Boolean.logicalAnd(!GraphicsEnvironment.isHeadless(), !isTestMode()),
							() -> jfc.showOpenDialog(null) == JFileChooser.APPROVE_OPTION),
					() -> setText(instance.jtcKeyStore, getAbsolutePath(jfc.getSelectedFile())));
			//
		} else if (Objects.equals(source, instance.btnCopyTable)) {
			//
			setContents(testAndGet(!isTestMode(), () -> getSystemClipboard(Toolkit.getDefaultToolkit())),
					new StringSelection(toString(instance.dtm)), null);
			//
		} else if (Objects.equals(source, instance.btnCopyFile)) {
			//
			setContents(testAndGet(!isTestMode(), () -> getSystemClipboard(Toolkit.getDefaultToolkit())),
					new StringSelection(getText(instance.jtcFile)), null);
			//
		} else if (Objects.equals(source, instance.btnExport)) {
			//
			final File file = new File(String.format("%1$tY%1$tm%1$td_%1$tH%1$tM.xlsx", new Date()));
			//
			try (final Workbook wb = new XSSFWorkbook();
					final OutputStream os = testAndGet(!isTestMode(), () -> new FileOutputStream(file))) {
				//
				final TableModel tm = instance.dtm;
				//
				Sheet sheet = null;
				//
				Row row = null;
				//
				CellStyle cellStyle = null;
				//
				CreationHelper creationHelper = null;
				//
				DataFormat dataFormat = null;
				//
				for (int i = 0; i < getRowCount(tm); i++) {
					//
					row = createRow(sheet = ObjectUtils.getIfNull(sheet, wb::createSheet),
							getPhysicalNumberOfRows(sheet));
					//
					cellStyle = ObjectUtils.getIfNull(cellStyle, () -> createCellStyle(wb));
					//
					creationHelper = ObjectUtils.getIfNull(creationHelper, () -> getCreationHelper(wb));
					//
					if (dataFormat == null && (dataFormat = createDataFormat(creationHelper)) != null) {
						//
						setDataFormat(cellStyle, dataFormat.getFormat(DATE_FORMAT));
						//
					} // if
						//
					setCellValue(getText(instance.jtcKeyStore), tm, row, cellStyle);
					//
				} // for
					//
				autoSizeColumn(sheet);
				//
				write(wb, os);
				//
				setText(instance.jtcFile, getAbsolutePath(file));
				//
			} catch (final IOException e) {
				//
				error(LOG, getMessage(e), e);
				//
			} // try
				//
		} // if
			//
	}

	private static void setCellValue(final String string, final TableModel tm, final Row row,
			final CellStyle cellStyle) {
		//
		final int columnCount = getColumnCount(tm);
		//
		Cell cell = null;
		//
		Object value = null;
		//
		Date date = null;
		//
		for (int j = 0; j < columnCount; j++) {
			//
			if (j == 0) {
				//
				setCellValue(createCell(row, getPhysicalNumberOfCells(row)), string);
				//
			} // if
				//
			cell = createCell(row, getPhysicalNumberOfCells(row));
			//
			if ((date = cast(Date.class, value = row != null ? getValueAt(tm, row.getRowNum(), j) : null)) != null) {
				//
				setCellStyle(cell, cellStyle);
				//
				setCellValue(cell, date);
				//
			} else {
				//
				setCellValue(cell, toString(value));
				//
			} // if
				//
		} // for
			//
	}

	private static String toString(final TableModel tm) {
		//
		final int columnCount = getColumnCount(tm);
		//
		final int[] maxLength = new int[Math.max(columnCount - 1, 0)];
		//
		forEach(IntStream.range(0, getRowCount(tm)), i -> {
			forEach(IntStream.range(0, columnCount - 1),
					j -> maxLength[j] = Math.max(maxLength[j], StringUtils.length(toString(getValueAt(tm, i, j)))));
		});
		//
		StringBuilder sb = null;
		//
		int length;
		//
		Object value = null;
		//
		for (int i = 0; i < getRowCount(tm); i++) {
			//
			length = StringUtils.length(sb = ObjectUtils.getIfNull(sb, StringBuilder::new));
			//
			for (int j = 0; j < columnCount; j++) {
				//
				if (StringUtils.length(sb) > length) {
					//
					append(sb, ' ');
					//
				} // if
					//
				value = getValueAt(tm, i, j);
				//
				if (j < columnCount - 1) {
					//
					append(sb, StringUtils.rightPad(toString(value), maxLength[j]));
					//
				} else {
					//
					append(sb, value);
					//
				} // if
					//
			} // for
				//
			append(sb, System.lineSeparator());
			//
		} // for
			//
		return toString(sb);
		//
	}

	private static Object getValueAt(final TableModel instance, final int rowIndex, final int columnIndex) {
		return instance != null ? instance.getValueAt(rowIndex, columnIndex) : null;
	}

	private static Clipboard getSystemClipboard(final Toolkit instance) {
		//
		if (instance == null) {
			//
			return null;
			//
		} // if
			//
		final int api = Opcodes.ASM9;
		//
		final List<Entry<Integer, String>> typeInsnList = new ArrayList<>();
		//
		final List<Integer> insnList = new ArrayList<>();
		//
		final List<Quartet<Integer, String, String, String>> methodInsnList = new ArrayList<>();
		//
		final List<Triple<String, String, String>> visitLocalVariableList = new ArrayList<>();
		//
		final MethodVisitor mv = new MethodVisitor(api) {

			@Override
			public void visitInsn(final int opcode) {
				add(insnList, opcode);
			}

			@Override
			public void visitLocalVariable(final String name, final String descriptor, final String signature,
					final Label start, final Label end, final int index) {
				add(visitLocalVariableList, Triple.of(name, descriptor, descriptor));
			}

			@Override
			public void visitMethodInsn(final int opcode, final String owner, final String name,
					final String descriptor, boolean isInterface) {
				add(methodInsnList, Quartet.with(opcode, owner, name, descriptor));
			}

			@Override
			public void visitTypeInsn(final int opcode, final String type) {
				add(typeInsnList, Pair.of(opcode, type));
			}

		};
		//
		final ClassVisitor cv = new ClassVisitor(api) {
			//
			@Override
			public MethodVisitor visitMethod(final int access, final String name, final String descriptor,
					final String signature, final String[] exceptions) {
				//
				return Objects.equals(name, "getSystemClipboard") ? mv
						: super.visitMethod(access, name, descriptor, signature, exceptions);
				//
			}
			//
		};
		//
		final Class<?> clz = getClass(instance);
		//
		try (final InputStream is = getResourceAsStream(clz,
				String.format("/%1$s.class", replace(getName(clz), '.', '/')))) {
			//
			new ClassReader(is).accept(cv, 0);
			//
		} catch (final IOException e) {
			//
			error(LOG, getMessage(e), e);
			//
		} // try
			//
		if (CollectionUtils.isEqualCollection(typeInsnList,
				Collections.singleton(Pair.of(187, "java/awt/HeadlessException")))
				&& CollectionUtils.isEqualCollection(insnList, Arrays.asList(89, 191))
				&& CollectionUtils.isEqualCollection(methodInsnList,
						Collections.singleton(Quartet.with(183, "java/awt/HeadlessException", "<init>", "()V")))
				&& CollectionUtils.isEqualCollection(visitLocalVariableList,
						Collections
								.singleton(Triple.of("this", "Lsun/awt/HeadlessToolkit;", "Lsun/awt/HeadlessToolkit;")))
				&& GraphicsEnvironment.isHeadless()) {
			//
			return null;
			//
		} // if
			//
		return instance.getSystemClipboard();
		//
	}

	private static void setContents(final Clipboard instance, final Transferable contents, final ClipboardOwner owner) {
		if (instance != null) {
			instance.setContents(contents, owner);
		}
	}

	private static Border getBorder(final JComponent instance) {
		return instance != null ? instance.getBorder() : null;
	}

	private static void setBorder(final JComponent instance, final Border border) {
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
						f -> Objects.equals(getName(f), OBJECT_LOCK)), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		if (field == null || Narcissus.getField(instance, field) != null) {
			//
			instance.setBorder(border);
			//
		} // if
			//
	}

	@Override
	public void changedUpdate(final DocumentEvent evt) {
		//
		if (Objects.equals(getDocument(evt), documentPassword)) {
			//
			setBorder(jtcPassword, border = ObjectUtils.getIfNull(border, getBorder(jtcPassword)));
			//
		} // if
			//
	}

	@Override
	public void insertUpdate(final DocumentEvent evt) {
		//
		if (Objects.equals(getDocument(evt), documentPassword)) {
			//
			setBorder(jtcPassword, border = ObjectUtils.getIfNull(border, getBorder(jtcPassword)));
			//
		} // if
			//
	}

	@Override
	public void removeUpdate(final DocumentEvent evt) {
		//
		if (Objects.equals(getDocument(evt), documentPassword)) {
			//
			setBorder(jtcPassword, border = ObjectUtils.getIfNull(border, getBorder(jtcPassword)));
			//
		} // if
			//
	}

	private static Document getDocument(final DocumentEvent instance) {
		return instance != null ? instance.getDocument() : null;
	}

	private static boolean testAndGetAsBoolean(final boolean condition, final BooleanSupplier booleanSupplier) {
		return condition && getAsBoolean(booleanSupplier);
	}

	private static Object getSource(final EventObject instance) {
		return instance != null ? instance.getSource() : null;
	}

	private static void forEach(final IntStream instance, final IntConsumer action) {
		if (instance != null) {
			instance.forEach(action);
		}
	}

	private static ZonedDateTime atStartOfDay(final LocalDate instance, final ZoneId zoneId) {
		//
		if (instance == null || zoneId == null) {
			//
			return null;
			//
		} // if
			//
		final Field field = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(
						stream(testAndApply(Objects::nonNull, getClass(zoneId), FieldUtils::getAllFieldsList, null)),
						x -> Objects.equals(getName(x), "rules")), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		return field == null || Narcissus.getField(zoneId, field) != null ? instance.atStartOfDay(zoneId) : null;
		//
	}

	private static LocalDate getDate(final DatePicker instance) {
		return instance != null ? instance.getDate() : null;
	}

	private static void setDate(final DatePicker instance, final LocalDate optionalDate) {
		//
		if (instance == null) {
			//
			return;
			//
		} // if
			//
		final Field field = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(FieldUtils.getAllFieldsList(getClass(instance)).stream(),
						f -> Objects.equals(getName(f), "dateTextField")), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		if (field == null || Narcissus.getField(instance, field) != null) {
			//
			instance.setDate(optionalDate);
			//
		} // if
			//
	}

	private static int getRowCount(final TableModel instance) {
		return instance != null ? instance.getRowCount() : 0;
	}

	private static int getColumnCount(final TableModel instance) {
		return instance != null ? instance.getColumnCount() : 0;
	}

	private static void removeRow(final DefaultTableModel instance, final int row) {
		//
		if (instance == null) {
			//
			return;
			//
		} // if
			//
		final Field field = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(FieldUtils.getAllFieldsList(getClass(instance)).stream(),
						f -> Objects.equals(getName(f), "dataVector")), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		if (field == null || IterableUtils.size(cast(Iterable.class, Narcissus.getField(instance, field))) > row) {
			//
			instance.removeRow(row);
			//
		} // if
			//
	}

	private static void addRow(final DefaultTableModel instance, final Object[] row) {
		//
		if (instance == null) {
			//
			return;
			//
		} // if
			//
		final Field field = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(FieldUtils.getAllFieldsList(getClass(instance)).stream(),
						f -> Objects.equals(getName(f), "dataVector")), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		if ((field == null || Narcissus.getField(instance, field) != null)) {
			//
			instance.addRow(row);
			//
		} // if
			//
	}

	private static void error(final Logger instance, final String msg, final Throwable t) {
		if (instance != null) {
			instance.error(msg, t);
		}
	}

	private static String getMessage(final Throwable instance) {
		return instance != null ? instance.getMessage() : null;
	}

	private static LocalDate toLocalDate(final ZonedDateTime instance) {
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
						x -> Objects.equals(getName(x), "dateTime")), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		return field == null || Narcissus.getField(instance, field) != null ? instance.toLocalDate() : null;
		//
	}

	private static ZonedDateTime atZone(final Instant instance, final ZoneId zoneId) {
		//
		if (instance == null || zoneId == null) {
			//
			return null;
			//
		} // if
			//
		final Field field = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(
						stream(testAndApply(Objects::nonNull, getClass(zoneId), FieldUtils::getAllFieldsList, null)),
						x -> Objects.equals(getName(x), "rules")), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		return field == null || Narcissus.getField(zoneId, field) != null ? instance.atZone(zoneId) : null;
		//
	}

	private static Instant toInstant(final Date instance) {
		return instance != null ? instance.toInstant() : null;
	}

	private static Instant toInstant(final ChronoZonedDateTime<?> instance) {
		return instance != null ? instance.toInstant() : null;
	}

	private static void setText(final JTextComponent instance, final String text) {
		//
		if (instance == null) {
			//
			return;
			//
		} // if
			//
		Field field = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(
						stream(testAndApply(Objects::nonNull, getClass(instance), FieldUtils::getAllFieldsList, null)),
						x -> Objects.equals(getName(x), "model")), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		if ((field == null || Narcissus.getField(instance, field) != null) && ((field = testAndApply(
				x -> IterableUtils.size(x) == 1,
				collect(filter(
						stream(testAndApply(Objects::nonNull, getClass(text), FieldUtils::getAllFieldsList, null)),
						x -> Objects.equals(getName(x), VALUE)), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null)) == null || Narcissus.getField(text, field) != null)) {
			//
			instance.setText(text);
			//
		} // if
			//
	}

	private static String getText(final JTextComponent instance) {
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
						x -> Objects.equals(getName(x), "model")), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		return field == null || Narcissus.getField(instance, field) != null ? instance.getText() : null;
		//
	}

	private static boolean isGui() {
		//
		if (Objects.equals(getName(getClass(FileSystems.getDefault())), "sun.nio.fs.MacOSXFileSystem")) {
			//
			return System.console() == null;
			//
		} // if
			//
		if (isWindows()) {
			//
			final Matcher matcher = matcher(Pattern.compile("\\d+"), getName(ManagementFactory.getRuntimeMXBean()));
			//
			if (find(matcher)) {
				//
				return BooleanUtils.toBooleanDefaultIfNull(testAndApply(NumberUtils::isDigits, group(matcher),
						x -> endsWith(Kernel32Util.QueryFullProcessImageName(NumberUtils.toInt(x), 0), "javaw.exe"),
						null), false);
				//
			} // if
				//
		} // if
			//
		return false;
		//
	}

	private static boolean endsWith(final String instance, final String suffix) {
		//
		if (instance == null || suffix == null) {
			//
			return false;
			//
		} // if
			//
		final Field field = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(
						stream(testAndApply(Objects::nonNull, getClass(instance), FieldUtils::getAllFieldsList, null)),
						x -> Objects.equals(getName(x), VALUE)), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		return (field == null || Boolean.logicalAnd(Narcissus.getField(instance, field) != null,
				Narcissus.getField(suffix, field) != null)) && instance.endsWith(suffix);
		//
	}

	private static boolean find(final Matcher instance) {
		//
		if (instance == null) {
			//
			return false;
			//
		} // if
			//
		final Field field = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(
						stream(testAndApply(Objects::nonNull, getClass(instance), FieldUtils::getAllFieldsList, null)),
						f -> Objects.equals(getName(f), "groups")), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		return (field == null || Narcissus.getField(instance, field) != null) && instance.find();
		//
	}

	private static boolean isWindows() {
		return Objects.equals(getName(getClass(FileSystems.getDefault())), "sun.nio.fs.WindowsFileSystem");
	}

	private static boolean checkDate(final DateFormat df, final String string) {
		//
		Field field = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(stream(FieldUtils.getAllFieldsList(String.class)),
						f -> Objects.equals(getName(f), VALUE)), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		if (field != null && string != null && Narcissus.getField(string, field) == null) {
			//
			return false;
			//
		} // if
			//
		if (StringUtils.length(toString(testAndApply((a, b) -> Boolean.logicalAnd(a != null, b != null), df,
				testAndApply(x -> IterableUtils.size(x) == 1, collect(
						filter(stream(testAndApply(Objects::nonNull, getClass(df), FieldUtils::getAllFieldsList, null)),
								f -> Objects.equals(getName(f), "pattern")),
						Collectors.toList()), x -> IterableUtils.get(x, 0), null),
				Narcissus::getField, null))) != StringUtils.length(string)) {
			//
			return false;
			//
		} // if
			//
		final Matcher matcher = matcher(
				testAndApply(Objects::nonNull, getPatternStringBySimpleDateFormat(df), Pattern::compile, null), string);
		//
		final Iterable<String> dateFormatSymbols = getDataFormatSymbolsBySimpleDateFormat(df);
		//
		if (Boolean.logicalOr(!matches(matcher), groupCount(matcher) != IterableUtils.size(dateFormatSymbols))) {
			//
			return false;
			//
		} // if
			//
		final List<Field> fields = getFieldsByNames(Calendar.class, getFieldNames(dateFormatSymbols));
		//
		Calendar calendar = null;
		//
		int integer, intField;
		//
		boolean month = false;
		//
		for (int i = 0; i < IterableUtils.size(fields); i++) {
			//
			if (or((field = IterableUtils.get(fields, i)) == null, !isStatic(field),
					!Objects.equals(getType(field), Integer.TYPE),
					(calendar = ObjectUtils.getIfNull(calendar, Calendar::getInstance)) == null)) {
				//
				continue;
				//
			} // if
				//
			if (Boolean.logicalOr((integer = Integer.parseInt(group(matcher, i + 1))) < testAndApplyAsInt(
					month = Objects.equals(getName(field), "MONTH"),
					calendar.getActualMinimum(intField = Narcissus.getStaticIntField(field)), x -> x + 1, x -> x),
					integer > testAndApplyAsInt(month, calendar.getActualMaximum(intField), x -> x + 1, x -> x))) {
				//
				return false;
				//
			} // if
				//
		} // for
			//
		return true;
		//
	}

	private static String group(final MatchResult instance) {
		//
		if (instance == null) {
			//
			return null;
			//
		} // if
			//
		final Field parentPattern = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(stream(FieldUtils.getAllFieldsList(getClass(instance))),
						f -> Objects.equals(getName(f), PARENT_PATTERN)), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		if (parentPattern == null || Narcissus.getField(instance, parentPattern) == null) {
			//
			return null;
			//
		} // if
			//
		final Field first = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(stream(FieldUtils.getAllFieldsList(getClass(instance))),
						f -> Objects.equals(getName(f), "first")), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		return first == null
				|| (Objects.equals(getType(first), Integer.TYPE) && Narcissus.getIntField(instance, first) >= 0)
						? instance.group()
						: null;
		//
	}

	private static String group(final MatchResult instance, final int group) {
		//
		if (instance == null) {
			//
			return null;
			//
		} // if
			//
		final Field parentPattern = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(stream(FieldUtils.getAllFieldsList(getClass(instance))),
						f -> Objects.equals(getName(f), PARENT_PATTERN)), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		if (parentPattern == null || Narcissus.getField(instance, parentPattern) == null) {
			//
			return null;
			//
		} // if
			//
		return instance.group(group);
		//
	}

	private static int groupCount(final MatchResult instance) {
		//
		if (instance == null) {
			//
			return 0;
			//
		} // if
			//
		final Field parentPattern = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(stream(FieldUtils.getAllFieldsList(getClass(instance))),
						f -> Objects.equals(getName(f), PARENT_PATTERN)), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		if (parentPattern == null || Narcissus.getField(instance, parentPattern) == null) {
			//
			return 0;
			//
		} // if
			//
		return instance.groupCount();
		//
	}

	private static List<Field> getFieldsByNames(final Class<?> clz, final Iterable<String> names) {
		//
		return collect(filter(stream(testAndApply(Objects::nonNull, clz, FieldUtils::getAllFieldsList, null)), f -> {
			//
			for (int i = 0; i < IterableUtils.size(names); i++) {
				//
				if (Objects.equals(StringUtils.substringAfter(IterableUtils.get(names, i), '_'), getName(f))) {
					//
					return isStatic(f);
					//
				} // if
					//
			} // for
				//
			return false;
			//
		}), Collectors.toList());
	}

	private static int testAndApplyAsInt(final boolean condition, final int integer,
			final IntUnaryOperator intUnaryOperatorTrue, final IntUnaryOperator intUnaryOperatorFalse) {
		return condition ? applyAsInt(intUnaryOperatorTrue, integer) : applyAsInt(intUnaryOperatorFalse, integer);
	}

	private static int applyAsInt(final IntUnaryOperator instance, final int integer) {
		return instance != null ? instance.applyAsInt(integer) : integer;
	}

	private static boolean or(final boolean a, final boolean b, final boolean... bs) {
		//
		boolean result = a || b;
		//
		if (result) {
			//
			return result;
			//
		} // if
			//
		for (int i = 0; bs != null && i < bs.length; i++) {
			//
			if (result |= bs[i]) {
				//
				return result;
				//
			} // if
				//
		} // for
			//
		return result;
		//
	}

	private static boolean checkFile(final File file) {
		//
		if (Boolean.logicalOr(!exists(file), !isFile(file))) {
			//
			info(LOG, "Please pass a valid file");
			//
			return false;
			//
		} else if (!canRead(file)) {
			//
			info(LOG, "Please pass a readable file");
			//
			return false;
			//
		} // if
			//
		return true;
		//
	}

	private static String getPatternStringBySimpleDateFormat(final Object instance) {
		//
		final int[] ints = toArray(map(chars(testAndApply(Objects::nonNull, cast(char[].class, testAndApply(
				(a, b) -> Boolean.logicalAnd(a != null, b != null), instance,
				testAndApply(x -> IterableUtils.size(x) == 1,
						collect(filter(stream(
								testAndApply(Objects::nonNull, getClass(instance), FieldUtils::getAllFieldsList, null)),
								f -> Objects.equals(getName(f), "compiledPattern")), Collectors.toList()),
						x -> IterableUtils.get(x, 0), null),
				Narcissus::getField, null)), CharBuffer::wrap, null)), c -> (int) c));
		//
		final String patternChars = patternChars();
		//
		final Integer TAG_QUOTE_ASCII_CHAR = cast(Integer.class, testAndApply(
				f -> Boolean.logicalAnd(isStatic(f), Objects.equals(getType(f), Integer.TYPE)),
				testAndApply(x -> IterableUtils.size(x) == 1,
						collect(filter(stream(
								testAndApply(Objects::nonNull, getClass(instance), FieldUtils::getAllFieldsList, null)),
								f -> Objects.equals(getName(f), "TAG_QUOTE_ASCII_CHAR")), Collectors.toList()),
						x -> IterableUtils.get(x, 0), null),
				Narcissus::getStaticField, null));
		//
		int index, count = 0;
		//
		StringBuilder sb = null;
		//
		String substring = null;
		//
		for (int i = 0; ints != null && i < ints.length; i++) {
			//
			index = ints[i] >>> 8;
			//
			count = ints[i] & 0xff;
			//
			if (intValue(TAG_QUOTE_ASCII_CHAR, index + 1) == index) {
				//
				append(sb = ObjectUtils.getIfNull(sb, StringBuilder::new), new String(new char[] { (char) count }));
				//
			} else if (Boolean.logicalOr(
					contains(Arrays.asList("y", "d"),
							substring = StringUtils.substring(patternChars, index, index + 1)),
					Boolean.logicalAnd(Objects.equals(substring, "M"), count == 2))) {
				//
				append(sb = ObjectUtils.getIfNull(sb, StringBuilder::new), String.format("(\\d{%1$s})", count));
				//
			} // if
				//
		} // for
			//
		return toString(sb);
		//
	}

	private static String patternChars() {
		//
		return toString(testAndApply(KeystoreCertificateExpiryReport::isStatic,
				testAndApply(x -> IterableUtils.size(x) == 1,
						collect(filter(stream(FieldUtils.getAllFieldsList(DateFormatSymbols.class)),
								f -> Objects.equals(getName(f), "patternChars")), Collectors.toList()),
						x -> IterableUtils.get(x, 0), null),
				Narcissus::getStaticField, null));
		//
	}

	private static Iterable<String> getDataFormatSymbolsBySimpleDateFormat(final Object instance) {
		//
		final int[] ints = toArray(map(chars(testAndApply(Objects::nonNull, cast(char[].class, testAndApply(
				(a, b) -> Boolean.logicalAnd(a != null, b != null), instance,
				testAndApply(x -> IterableUtils.size(x) == 1,
						collect(filter(stream(
								testAndApply(Objects::nonNull, getClass(instance), FieldUtils::getAllFieldsList, null)),
								f -> Objects.equals(getName(f), "compiledPattern")), Collectors.toList()),
						x -> IterableUtils.get(x, 0), null),
				Narcissus::getField, null)), CharBuffer::wrap, null)), c -> (int) c));
		//
		final String patternChars = patternChars();
		//
		final Integer TAG_QUOTE_ASCII_CHAR = cast(Integer.class, testAndApply(
				f -> Boolean.logicalAnd(isStatic(f), Objects.equals(getType(f), Integer.TYPE)),
				testAndApply(x -> IterableUtils.size(x) == 1,
						collect(filter(stream(
								testAndApply(Objects::nonNull, getClass(instance), FieldUtils::getAllFieldsList, null)),
								f -> Objects.equals(getName(f), "TAG_QUOTE_ASCII_CHAR")), Collectors.toList()),
						x -> IterableUtils.get(x, 0), null),
				Narcissus::getStaticField, null));
		//
		int index = 0;
		//
		List<String> list = null;
		//
		for (int i = 0; ints != null && i < ints.length; i++) {
			//
			if (intValue(TAG_QUOTE_ASCII_CHAR, index = ints[i] >>> 8) != index) {
				//
				add(list = ObjectUtils.getIfNull(list, ArrayList::new),
						StringUtils.substring(patternChars, index, index + 1));
				//
			} // if
				//
		} // for
			//
		return list;
		//
	}

	private static List<String> getFieldNames(final Iterable<String> iterable) {
		//
		final Collection<Field> fields = FieldUtils.getAllFieldsList(DateFormatSymbols.class);
		//
		final String patternChars = patternChars();
		//
		List<String> list = null;
		//
		for (int i = 0; i < IterableUtils.size(iterable); i++) {
			//
			final int indexOf = indexOf(patternChars, IterableUtils.get(iterable, i));
			//
			add(list = ObjectUtils.getIfNull(list,
					ArrayList::new), getName(
							cast(Field.class,
									testAndApply(x -> IterableUtils.size(x) == 1, collect(
											filter(stream(fields),
													f -> isStatic(f) && Objects.equals(getType(f), Integer.TYPE)
															&& Narcissus.getStaticIntField(f) == indexOf),
											Collectors.toList()), x -> IterableUtils.get(x, 0), null))));
			//
		} // for
			//
		return list;
		//
	}

	private static int indexOf(final String a, final String b) {
		//
		if (Boolean.logicalOr(a == null, b == null)) {
			//
			return -1;
			//
		} // if
			//
		final Field field = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(stream(FieldUtils.getAllFieldsList(String.class)),
						f -> Objects.equals(getName(f), VALUE)), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		return field == null || (Narcissus.getField(a, field) != null && Narcissus.getField(b, field) != null)
				? a.indexOf(b)
				: -1;
		//
	}

	private static String toString(final Object instance) {
		return instance != null ? instance.toString() : null;
	}

	private static <T, U, R> R testAndApply(final BiPredicate<T, U> predicate, final T t, final U u,
			final BiFunction<T, U, R> functionTrue, final BiFunction<T, U, R> functionFalse) {
		return predicate != null && predicate.test(t, u) ? apply(functionTrue, t, u) : apply(functionFalse, t, u);
	}

	private static <T, U, R> R apply(final BiFunction<T, U, R> instance, final T t, final U u) {
		return instance != null ? instance.apply(t, u) : null;
	}

	private static int intValue(final Number instance, final int defaultValue) {
		return instance != null ? instance.intValue() : defaultValue;
	}

	private static boolean isStatic(final Member instance) {
		return instance != null && Modifier.isStatic(instance.getModifiers());
	}

	private static boolean matches(final Matcher instance) {
		//
		if (instance == null) {
			//
			return false;
			//
		} // if
			//
		final Field groups = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(stream(FieldUtils.getAllFieldsList(getClass(instance))),
						f -> Objects.equals(getName(f), "groups")), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		if (groups == null || Narcissus.getField(instance, groups) == null) {
			//
			return false;
			//
		} // if
			//
		return instance.matches();
		//
	}

	private static Matcher matcher(final Pattern instance, final String input) {
		//
		if (instance == null || input == null) {
			//
			return null;
			//
		} // if
			//
		final Stream<Field> stream = testAndApply(Objects::nonNull,
				testAndApply(Objects::nonNull, getClass(instance), Narcissus::getDeclaredFields, null), Arrays::stream,
				null);
		//
		Field field = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(stream, f -> Objects.equals(getName(f), "normalizedPattern")), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		if (field != null && Narcissus.getField(instance, field) == null) {
			//
			return null;
			//
		} // if
			//
		return (field = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(stream(FieldUtils.getAllFieldsList(getClass(input))),
						f -> Objects.equals(getName(f), VALUE)), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null)) == null || Narcissus.getField(input, field) != null
						? instance.matcher(input)
						: null;
		//
	}

	private static boolean contains(final Collection<?> instance, final Object item) {
		return instance != null && instance.contains(item);
	}

	private static int[] toArray(final IntStream instance) {
		return instance != null ? instance.toArray() : null;
	}

	private static <T, R> Stream<R> map(final Stream<T> instance, final Function<? super T, ? extends R> mapper) {
		return instance != null ? instance.map(mapper) : null;
	}

	private static IntStream map(final IntStream instance, final IntUnaryOperator mapper) {
		return instance != null ? instance.map(mapper) : null;
	}

	private static IntStream chars(final CharSequence instance) {
		return instance != null ? instance.chars() : null;
	}

	private static StringBuilder append(final StringBuilder instance, final String string) {
		//
		if (instance == null) {
			//
			return instance;
			//
		} // if
			//
		Field field = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(stream(FieldUtils.getAllFieldsList(getClass(instance))),
						f -> Objects.equals(getName(f), VALUE)), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		if (field != null && Narcissus.getField(instance, field) == null) {
			//
			return instance;
			//
		} // if
			//
		return (field = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(
						stream(testAndApply(Objects::nonNull, getClass(string), FieldUtils::getAllFieldsList, null)),
						f -> Objects.equals(getName(f), VALUE)), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null)) == null || Narcissus.getField(string, field) != null
						? instance.append(string)
						: instance;
		//
	}

	private static StringBuilder append(final StringBuilder instance, final Object obj) {
		//
		if (instance == null) {
			//
			return instance;
			//
		} // if
			//
		final Field field = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(
						stream(testAndApply(Objects::nonNull, getClass(instance), FieldUtils::getAllFieldsList, null)),
						f -> Objects.equals(getName(f), VALUE)), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		return field == null || Narcissus.getField(instance, field) != null ? instance.append(obj) : instance;
		//
	}

	private static StringBuilder append(final StringBuilder instance, final char c) {
		//
		if (instance == null) {
			//
			return instance;
			//
		} // if
			//
		final Field field = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(
						stream(testAndApply(Objects::nonNull, getClass(instance), FieldUtils::getAllFieldsList, null)),
						f -> Objects.equals(getName(f), VALUE)), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		return field == null || Narcissus.getField(instance, field) != null ? instance.append(c) : instance;
		//
	}

	private static <T, R, E extends Throwable> R testAndApplyOrGet(final Predicate<T> predicate, final T value,
			final FailableFunction<T, R, E> function, final FailableSupplier<R, E> supplier) throws E {
		return test(predicate, value) ? apply(function, value) : get(supplier);
	}

	private static <T, E extends Throwable> T get(final FailableSupplier<T, E> instance) throws E {
		return instance != null ? instance.get() : null;
	}

	private static <V> Multimap<Integer, V> transformKey(final Multimap<Integer, V> instance) {
		//
		final Optional<Integer> optional = min(stream(keySet(instance)), ObjectUtils::compare);
		//
		if (optional != null && optional.isPresent()) {
			//
			return collect(stream(entries(instance)), Multimaps.toMultimap(entry -> {
				//
				final Integer key = getKey(entry);
				//
				return key != null ? Integer.valueOf(intValue(key, 0) - intValue(optional.get(), 0)) : key;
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
		boolean result = true;
		//
		try (final InputStream is = testAndApply(
				f -> and(f, KeystoreCertificateExpiryReport::exists, KeystoreCertificateExpiryReport::isFile), file,
				FileInputStream::new, null);
				final DataInputStream dis = testAndApply(Objects::nonNull, is, DataInputStream::new, null)) {
			//
			final List<Integer> keys = collect(sorted(stream(keySet(multimap))), Collectors.toList());
			//
			for (int i = 0; i < IterableUtils.size(keys); i++) {
				//
				if (!isValidKeyStore(get(multimap, IterableUtils.get(keys, i)), dis)) {
					//
					result = false;
					//
					break;
					//
				} // if
					//
			} // for
				//
			if (result) {
				//
				return available(dis) >= 4;
				//
			} // if
				//
		} // try
			//
		if (!result) {
			//
			try (final InputStream is = testAndApply(
					f -> and(f, KeystoreCertificateExpiryReport::exists, KeystoreCertificateExpiryReport::isFile), file,
					FileInputStream::new, null)) {
				//
				final boolean isTestMode = isTestMode();
				//
				// sun.security.util.DerValue(java.io.InputStream)
				//
				final List<Constructor<?>> cs1 = collect(
						filter(testAndApply(Objects::nonNull,
								testAndApply(Objects::nonNull, forName("sun.security.util.DerValue"),
										x -> getDeclaredConstructors(x), null),
								Arrays::stream, null),
								c -> Arrays.equals(getParameterTypes(c), new Class<?>[] { InputStream.class })),
						Collectors.toList());
				//
				final Object derValue = testAndGet(!isTestMode,
						() -> newInstance(
								testAndApply(x -> IterableUtils.size(x) == 1, cs1, x -> IterableUtils.get(x, 0), null),
								is));
				//
				List<Method> ms = collect(filter(
						testAndApply(Objects::nonNull,
								testAndApply(Objects::nonNull, getClass(derValue),
										KeystoreCertificateExpiryReport::getDeclaredMethods, null),
								Arrays::stream, null),
						m -> Boolean.logicalAnd(Objects.equals(getName(m), "toDerInputStream"),
								getParameterCount(m) == 0)),
						Collectors.toList());
				//
				final Method toDerInputStream = testAndApply(x -> IterableUtils.size(x) == 1, ms,
						x -> IterableUtils.get(x, 0), null);
				//
				final Object derInputStream = testAndGet(!isTestMode,
						() -> testAndApply((a, b) -> Boolean.logicalAnd(a != null, b != null), derValue,
								toDerInputStream, Narcissus::invokeMethod, null));
				//
				ms = collect(
						filter(testAndApply(Objects::nonNull,
								testAndApply(Objects::nonNull, getClass(derInputStream),
										KeystoreCertificateExpiryReport::getDeclaredMethods, null),
								Arrays::stream, null),
								m -> Boolean.logicalAnd(Objects.equals(getName(m), "getInteger"),
										getParameterCount(m) == 0)),
						Collectors.toList());
				//
				if (!Objects.equals(
						// sun.security.util.DerInputStream.getInteger()
						testAndApply((a, b) -> Boolean.logicalAnd(a != null, b != null), derInputStream,
								testAndApply(x -> IterableUtils.size(x) == 1, ms, x -> IterableUtils.get(x, 0), null),
								Narcissus::invokeMethod, null),
						// sun.security.pkcs12.PKCS12KeyStore.VERSION_3
						testAndApply(KeystoreCertificateExpiryReport::isStatic,
								testAndApply(x -> IterableUtils.size(x) == 1,
										collect(filter(
												stream(testAndApply(Objects::nonNull,
														forName("sun.security.pkcs12.PKCS12KeyStore"),
														FieldUtils::getAllFieldsList, null)),
												f -> Objects.equals(getName(f), "VERSION_3")), Collectors.toList()),
										x -> IterableUtils.get(x, 0), null),
								Narcissus::getStaticField, null))) {
					//
					return false;
					//
				} // if
					//
					// sun.security.pkcs.ContentInfo(sun.security.util.DerInputStream)
					//
				List<Constructor<?>> cs = collect(
						filter(testAndApply(Objects::nonNull,
								testAndApply(Objects::nonNull, forName("sun.security.pkcs.ContentInfo"),
										x -> getDeclaredConstructors(x), null),
								Arrays::stream, null),
								c -> Arrays.equals(getParameterTypes(c), new Class<?>[] { getClass(derInputStream) })),
						Collectors.toList());
				//
				final Object contentType = newInstance(
						testAndApply(x -> IterableUtils.size(x) == 1, cs, x -> IterableUtils.get(x, 0), null),
						derInputStream);
				//
				ms = collect(filter(
						testAndApply(Objects::nonNull,
								testAndApply(Objects::nonNull, getClass(contentType),
										KeystoreCertificateExpiryReport::getDeclaredMethods, null),
								Arrays::stream, null),
						m -> Boolean.logicalAnd(Objects.equals(getName(m), "getContentType"),
								getParameterCount(m) == 0)),
						Collectors.toList());
				//
				if (!Objects.equals(
						// sun.security.pkcs.ContentInfo.getContentType
						testAndApply((a, b) -> Boolean.logicalAnd(a != null, b != null), contentType,
								testAndApply(x -> IterableUtils.size(x) == 1, ms, x -> IterableUtils.get(x, 0), null),
								Narcissus::invokeMethod, null),
						// sun.security.pkcs.ContentInfo.DATA_OID
						testAndApply(KeystoreCertificateExpiryReport::isStatic,
								testAndApply(x -> IterableUtils.size(x) == 1,
										collect(filter(
												stream(testAndApply(Objects::nonNull, getClass(contentType),
														FieldUtils::getAllFieldsList, null)),
												f -> Objects.equals(getName(f), "DATA_OID")), Collectors.toList()),
										x -> IterableUtils.get(x, 0), null),
								Narcissus::getStaticField, null))) {
					//
					return false;
					//
				} // if
					//
				result = true;
				//
			} catch (final ReflectiveOperationException e) {
				//
				return false;
				//
			} // try
				//
		} // if
			//
		return result;
		//
	}

	private static <T, E extends Throwable> T testAndGet(final boolean condition, final FailableSupplier<T, E> supplier)
			throws E {
		return condition ? get(supplier) : null;
	}

	private static Class<?>[] getParameterTypes(final Executable instance) {
		//
		if (instance == null) {
			//
			return null;
			//
		} // if
			//
		final Stream<Field> stream = testAndApply(Objects::nonNull, Narcissus.getDeclaredFields(getClass(instance)),
				Arrays::stream, null);
		//
		final Field field = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(stream, f -> Objects.equals(getName(f), "parameterTypes")), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		return field == null || Narcissus.getField(instance, field) != null ? instance.getParameterTypes() : null;
		//
	}

	private static int getParameterCount(final Executable instance) {
		//
		if (instance == null) {
			//
			return 0;
			//
		} // if
			//
		final Stream<Field> stream = testAndApply(Objects::nonNull, Narcissus.getDeclaredFields(getClass(instance)),
				Arrays::stream, null);
		//
		final Field field = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(stream, f -> Objects.equals(getName(f), "parameterTypes")), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		return field == null || Narcissus.getField(instance, field) != null ? instance.getParameterCount() : 0;
		//
	}

	private static boolean isTestMode() {
		try {
			return Class.forName("org.testng.annotations.Test") != null;
		} catch (final ClassNotFoundException e) {
			return false;
		}
	}

	private static Constructor<?>[] getDeclaredConstructors(final Class<?> instance) {
		return instance != null ? instance.getDeclaredConstructors() : null;
	}

	private static Method[] getDeclaredMethods(final Class<?> instance) {
		return instance != null ? instance.getDeclaredMethods() : null;
	}

	private static Class<?> forName(final String instance) {
		try {
			return instance != null ? Class.forName(instance) : null;
		} catch (final Throwable e) {
			return null;
		}
	}

	private static <T> T newInstance(final Constructor<T> instance, final Object... args)
			throws InstantiationException, IllegalAccessException, InvocationTargetException {
		//
		if (instance == null) {
			//
			return null;
			//
		} // if
			//
		final Stream<Field> stream = testAndApply(Objects::nonNull, Narcissus.getDeclaredFields(getClass(instance)),
				Arrays::stream, null);
		//
		final Field clazz = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(stream, f -> Objects.equals(getName(f), "clazz")), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		return clazz == null || Narcissus.getField(instance, clazz) != null ? instance.newInstance(args) : null;
		//
	}

	private static boolean isValidKeyStore(final Collection<Integer> collection, final DataInputStream dis)
			throws IOException {
		//
		if (IterableUtils.size(collection) == 1) {
			//
			if (dis == null || available(dis) < 4 || dis.readInt() != intValue(IterableUtils.get(collection, 0), 0)) {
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
			Integer integer = null;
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
		return instance != null ? instance.min(comparator) : Optional.empty();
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
				|| (Objects.equals(getType(field), Boolean.TYPE) && Narcissus.getBooleanField(instance, field))
						? instance.aliases()
						: null;
		//
	}

	private static Class<?> getType(final Field instance) {
		return instance != null ? instance.getType() : null;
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
				|| (Objects.equals(getType(field), Boolean.TYPE) && Narcissus.getBooleanField(instance, field))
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
		Map<String, String> map = null;
		//
		Entry<String, String> entry = null;
		//
		for (int i = 0; i < length(ss); i++) {
			//
			if ((entry = toEntry(ArrayUtils.get(ss, i))) == null) {
				//
				continue;
				//
			} // if
				//
			put(map = ObjectUtils.getIfNull(map, LinkedHashMap::new), getKey(entry), getValue(entry));
			//
		} // for
			//
		return map;
		//
	}

	private static Entry<String, String> toEntry(final String string) {
		//
		final Field field = testAndApply(x -> IterableUtils.size(x) == 1,
				collect(filter(
						stream(testAndApply(Objects::nonNull, getClass(string), FieldUtils::getAllFieldsList, null)),
						f -> Objects.equals(getName(f), VALUE)), Collectors.toList()),
				x -> IterableUtils.get(x, 0), null);
		//
		if (string != null && field != null && Narcissus.getField(string, field) == null) {
			//
			return null;
			//
		} // if
			//
		if (Objects.equals(string, "=")) {
			//
			return Pair.of("", "");
			//
		} else if (string != null && string.length() == 2 && string.charAt(0) == '=') {
			//
			return Pair.of("", string.substring(1, string.length()));
			//
		} else if (string != null && string.length() == 2 && string.charAt(string.length() - 1) == '=') {
			//
			return Pair.of(string.substring(0, string.length() - 1), "");
			//
		} else if (string != null && string.indexOf('=') >= 0 && string.indexOf('=') == string.lastIndexOf('=')) {
			//
			return Pair.of(StringUtils.substringBefore(string, '='), StringUtils.substringAfter(string, '='));
			//
		} else if (string != null && string.length() > 2 && string.indexOf('=') != string.lastIndexOf('=')) {
			//
			return Pair.of(StringUtils.substring(string, 0, string.indexOf('=')),
					StringUtils.substring(string, string.indexOf('=') + 1));
			//
		} // if
			//
		return null;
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

	private static String getName(final RuntimeMXBean instance) {
		return instance != null ? instance.getName() : null;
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

	private static <T> void forEach(final Iterable<T> instance, final Consumer<? super T> action) {
		if (instance != null) {
			instance.forEach(action);
		}
	}

	private static <T> void forEach(final Stream<T> instance, final Consumer<? super T> action) {
		if (instance != null) {
			instance.forEach(action);
		}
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