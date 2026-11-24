package org.necrotic.client;

import org.necrotic.Configuration;

import javax.swing.*;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.nio.file.Files;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;


public class CacheDownloader implements Runnable {
	private static final String CACHE_PATH = System.getProperty("user.home") + File.separator + Configuration.CACHE_DIRECTORY_NAME + File.separator;

	private static final String ZIP_URL = Configuration.CACHE_URL;


	private static final String VERSION_FILE = CACHE_PATH + "cache_version.txt";
	private static final int CACHE_VERSION = Configuration.CACHE_VERSION;

	private CacheDownloader.GUI g;

	@SuppressWarnings("resource")  //
	public long getCurrentVersion() {
		try {
			File cacheDir = new File(CACHE_PATH);
			if (!cacheDir.exists() && !cacheDir.mkdirs()) return -1;
			File versionDir = new File(VERSION_FILE);

			if (!versionDir.exists()) {
				versionDir.createNewFile();
				return -1;
			}

			return Long.parseLong(new BufferedReader(new InputStreamReader(new FileInputStream(VERSION_FILE))).readLine());
		} catch (Exception e) {
			return -1;
		}
	}

	public long getNewestVersion() {
		try {
			return openConnection().getContentLengthLong();
		} catch (Exception e) {
			handleException(e);
			return -1;
		}
	}

	private void handleException(Exception e) {
		StringBuffer strBuff = new StringBuffer();

		strBuff.append("Please Screenshot this message, and send it to an admin!\r\n\r\n");
		strBuff.append(e.getClass().getName() + " \"" + e.getMessage() + "\"\r\n");

		for (StackTraceElement s : e.getStackTrace()) {
			strBuff.append(s.toString() + "\r\n");
		}

		alert("Exception [" + e.getClass().getSimpleName() + "]", strBuff.toString(), true);
	}

	private void alert(String title, String msg, boolean error) {
		Runnable showAlert = () -> JOptionPane.showMessageDialog(null, msg, title,
				(error ? JOptionPane.ERROR_MESSAGE : JOptionPane.PLAIN_MESSAGE));
		if (SwingUtilities.isEventDispatchThread()) showAlert.run();
		else SwingUtilities.invokeLater(showAlert);
	}

	public boolean running;

	@SuppressWarnings("resource")
	@Override
	public void run() {
		try {
			long newest = CACHE_VERSION;
			long current = getCurrentVersion();

			if (newest != current) {
				SwingUtilities.invokeAndWait(() -> {
					g = new CacheDownloader.GUI();
					g.setLocationRelativeTo(null);
					g.setVisible(true);
				});
				updateCache();
				running = true;
				try (FileOutputStream versionOutput = new FileOutputStream(VERSION_FILE)) {
					versionOutput.write(String.valueOf(newest).getBytes("UTF-8"));
				}
				SwingUtilities.invokeLater(g::dispose);
			}
		} catch (Exception e) {
			running = false;
			handleException(e);
		}
	}


	private void updateCache() {
		File clientZip = downloadCache();

		if (clientZip != null) {
			unZip(clientZip);
		}
	}

	private void unZip(File clientZip) {
		try {
			unZipFile(clientZip, new File(Signlink.getCacheDirectory()));
			Files.delete(clientZip.toPath());
		} catch (Exception e) {
			handleException(e);
		}
	}

	private void unZipFile(File zipFile, File outFile) throws IOException {
		g.setStatus("Extracting Rune-Escape Cache");
		g.setPercent(0);
		long max = Math.max(1L, zipFile.length());
		long curr = 0;
		String destinationRoot = outFile.getCanonicalPath() + File.separator;

		try (ZipInputStream in = new ZipInputStream(new BufferedInputStream(new FileInputStream(zipFile)))) {
		ZipEntry e;
		while ((e = in.getNextEntry()) != null) {
			File destination = new File(outFile, e.getName());
			if (!destination.getCanonicalPath().startsWith(destinationRoot)) {
				throw new IOException("Unsafe cache entry: " + e.getName());
			}
			if (e.isDirectory()) {
				if (!destination.exists() && !destination.mkdirs()) {
					throw new IOException("Unable to create cache directory: " + destination);
				}
			} else {
				File parent = destination.getParentFile();
				if (!parent.exists() && !parent.mkdirs()) {
					throw new IOException("Unable to create cache directory: " + parent);
				}
				try (FileOutputStream out = new FileOutputStream(destination)) {
				byte[] b = new byte[1024];
				int len;
				while ((len = in.read(b, 0, b.length)) > -1) {
					curr += len;
					out.write(b, 0, len);
					g.setPercent((int) Math.min(100L, (curr * 100L) / max));
				}
				}
				running = false;
			}
		}
		}
	}

	private File downloadCache() {
		g.setStatus("Downloading...");
		File dir = new File(CACHE_PATH);
		if (!dir.exists())
			dir.mkdirs();
		File ret = new File(CACHE_PATH + (Configuration.BETA ? "Rune-EscapeBeta.zip.part" : "cache-v1.1.zip.part"));

		try (OutputStream out = new FileOutputStream(ret)) {
			URLConnection conn = openConnection();
			InputStream in = conn.getInputStream();

			long max = Math.max(1L, conn.getContentLengthLong());
			long curr = 0;

			byte[] b = new byte[1024];

			int len;

			while ((len = in.read(b, 0, b.length)) > -1) {
				out.write(b, 0, len);
				curr += len;
				g.setPercent((int) ((curr * 100) / max));
			}

			out.flush();
			in.close();
			return ret;
		} catch (Exception e) {
			handleException(e);
			running = false;
			ret.delete();
			return null;
		}
	}

	private URLConnection openConnection() throws IOException {
		URLConnection connection = new URL(ZIP_URL).openConnection();
		connection.setConnectTimeout(15000);
		connection.setReadTimeout(60000);
		if (connection instanceof HttpURLConnection) {
			HttpURLConnection http = (HttpURLConnection) connection;
			int status = http.getResponseCode();
			if (status < 200 || status >= 300) {
				throw new IOException("Cache server returned HTTP " + status + " for " + ZIP_URL);
			}
		}
		return connection;
	}

	public class GUI extends JFrame {
		private static final long serialVersionUID = 1L;

		/** Creates new form GUI */
		public GUI() {
			try {
				UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
			} catch (Exception ignored) {

			}

			initComponents();
		}

		/**
		 * This method is called from within the constructor to initialize the
		 * form. WARNING: Do NOT modify this code. The content of this method is
		 * always regenerated by the Form Editor.
		 */
		private void initComponents() {
			jProgressBar1 = new JProgressBar();
			jLabel1 = new JLabel();
			jLabel2 = new JLabel();
			jLabel3 = new JLabel();

			setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
			setTitle("The Rune-Escape Cache is downloading...");

			addWindowListener(new java.awt.event.WindowAdapter() {
				public void windowClosing(java.awt.event.WindowEvent evt) {
					formWindowClosing(evt);
				}
			});

			jLabel1.setText("Status:");
			jLabel2.setText("N/A");
			jLabel3.setText("0%");

			GroupLayout layout = new GroupLayout(getContentPane());
			getContentPane().setLayout(layout);
			layout.setHorizontalGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING).addGroup(
					layout.createSequentialGroup()
							.addContainerGap()
							.addGroup(
									layout.createParallelGroup(GroupLayout.Alignment.LEADING)
											.addGroup(
													layout.createSequentialGroup().addComponent(jLabel1).addPreferredGap(LayoutStyle.ComponentPlacement.RELATED).addComponent(jLabel2).addPreferredGap(LayoutStyle.ComponentPlacement.RELATED, 304, Short.MAX_VALUE)
															.addComponent(jLabel3)).addComponent(jProgressBar1, GroupLayout.Alignment.TRAILING, GroupLayout.DEFAULT_SIZE, 380, Short.MAX_VALUE)).addContainerGap()));
			layout.setVerticalGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING).addGroup(
					layout.createSequentialGroup()
							.addContainerGap()
							.addGroup(
									layout.createParallelGroup(GroupLayout.Alignment.LEADING, false)
											.addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(jLabel2, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE).addComponent(jLabel3))
											.addComponent(jLabel1, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)).addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
							.addComponent(jProgressBar1, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE).addContainerGap(GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));
			pack();
		}

		private void formWindowClosing(java.awt.event.WindowEvent evt) {

		}

		private int percent = 0;

		public void setStatus(String s) {
			SwingUtilities.invokeLater(() -> jLabel2.setText(s));
		}

		public String getStatus() {
			return jLabel2.getText();
		}

		public void setPercent(int amount) {
			percent = amount;
			SwingUtilities.invokeLater(() -> {
				jLabel3.setText(amount + "%");
				jProgressBar1.setValue(amount);
			});
		}

		public int getPercent() {
			return percent;
		}

		private JLabel jLabel1;
		private JLabel jLabel2;
		private JLabel jLabel3;
		private JProgressBar jProgressBar1;
	}
}
