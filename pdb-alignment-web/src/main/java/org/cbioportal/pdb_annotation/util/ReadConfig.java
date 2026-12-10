package org.cbioportal.pdb_annotation.util;

import java.io.InputStream;
import java.util.*;
import org.apache.log4j.Logger;

/**
 *
 * Read application.properties by singleton design pattern
 *
 * @author Juexin Wang
 *
 */
public class ReadConfig {
    static final Logger log = Logger.getLogger(ReadConfig.class);

    private static ReadConfig rcObj;

    public static String blastp;
    public static String workspace;
    public static String uploaddir;
    public static String pdbSeqresFastaFile;
    public static String blastParaThreads;
    public static String blastEvalue;
    public static String blastWordsize;
    public static String blastGapopen;
    public static String blastGapextend;
    public static String blastMatrix;
    public static String blastComp;
    public static String blastThreshold;
    public static String blastWindowsize;
    public static String gnApiEnsemblUrl;
    public static String gnApiGnUrl;
    public static String gnApiGnSNPUrl;

    public static boolean isPositiveInteger(String str) {
        return str.matches("\\d+"); // match a number with positive integer.
    }

    public static boolean isNumeric(String str) {
        return str.matches("-?\\d+(\\.\\d+)?"); // match a number with optional
        // '-' and decimal.
    }

    public static boolean isFolder(String str) {
        return str.matches("/.+/"); // match a folder start with / and end with
        // /
    }

    // TODO:
    // Check value of application.properties
    public void checkValue(String inStr) {

    }

    private ReadConfig() {

        try {
            Properties prop = new Properties();
            prop.load(CommandProcessUtil.class.getClassLoader().getResourceAsStream("application.properties"));

            // application-local.properties (gitignored, machine-specific) overrides
            // matching keys above, same file the setup docs tell you to create.
            InputStream localStream = CommandProcessUtil.class.getClassLoader()
                    .getResourceAsStream("application-local.properties");
            if (localStream != null) {
                prop.load(localStream);
            }

            // Set all constants. Each can be overridden at runtime without
            // rebuilding the jar - see lookup().
            ReadConfig.blastp = lookup(prop, "blastp");
            ReadConfig.workspace = lookup(prop, "workspace");
            ReadConfig.uploaddir = lookup(prop, "uploaddir");
            ReadConfig.pdbSeqresFastaFile = lookup(prop, "pdb_seqres_fasta_file");
            ReadConfig.blastParaThreads = lookup(prop, "blast_para_threads");
            ReadConfig.blastEvalue = lookup(prop, "blast_evalue");
            ReadConfig.blastWordsize = lookup(prop, "blast_wordsize");
            ReadConfig.blastGapopen = lookup(prop, "blast_gapopen");
            ReadConfig.blastGapextend = lookup(prop, "blast_gapextend");
            ReadConfig.blastMatrix = lookup(prop, "blast_matrix");
            ReadConfig.blastComp = lookup(prop, "blast_compbasedstats");
            ReadConfig.blastThreshold = lookup(prop, "blast_threshold");
            ReadConfig.blastWindowsize = lookup(prop, "blast_windowsize");
            ReadConfig.gnApiEnsemblUrl = lookup(prop, "gn.api.ensembl.url");
            ReadConfig.gnApiGnUrl = lookup(prop, "gn.api.genomenexus.url");
            ReadConfig.gnApiGnSNPUrl = lookup(prop, "gn.api.genomenexus.dbsnp.url");

        } catch (Exception ex) {
            log.error("[CONFIG] Error in Reading application.properties: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    /**
     * Environment variable name for a property key, following Spring Boot's
     * convention: upper case, with '.' and '-' replaced by '_'
     * (e.g. blast_para_threads -> BLAST_PARA_THREADS,
     * gn.api.ensembl.url -> GN_API_ENSEMBL_URL).
     */
    static String envName(String key) {
        return key.toUpperCase(Locale.ROOT).replace('.', '_').replace('-', '_');
    }

    /**
     * Resolve a setting, highest precedence first:
     * 1. Java system property with the same key (-Dblast_para_threads=4)
     * 2. Environment variable named by envName(key) (BLAST_PARA_THREADS=4)
     * 3. application-local.properties / application.properties on the classpath
     *
     * This matches how Spring Boot resolves its own settings (spring.*,
     * server.*), so the whole app can be configured the same way, e.g. from a
     * Kubernetes ConfigMap.
     */
    static String lookup(Properties prop, String key) {
        String value = System.getProperty(key);
        String source = "system property";
        if (value == null) {
            value = System.getenv(envName(key));
            source = "environment variable " + envName(key);
        }
        if (value == null) {
            value = prop.getProperty(key);
            source = null;
        }
        if (value == null) {
            throw new IllegalStateException("Missing required setting '" + key + "' (set it in application.properties or as "
                    + envName(key) + ")");
        }
        if (source != null) {
            log.info("[CONFIG] " + key + " overridden by " + source);
        }
        return value.trim();
    }

    /**
     * Get and set Methods
     */

    public static ReadConfig getInstance() {
        if (rcObj == null) {
            rcObj = new ReadConfig();
        }
        return rcObj;
    }

    public static ReadConfig getRcObj() {
        return rcObj;
    }

    public static String getBlastp() {
        return blastp;
    }

    public static void setBlastp(String blastp) {
        ReadConfig.blastp = blastp;
    }

    public static String getWorkspace() {
        return workspace;
    }

    public static void setWorkspace(String workspace) {
        ReadConfig.workspace = workspace;
    }

    public static String getUploaddir() {
        return uploaddir;
    }

    public static void setUploaddir(String uploaddir) {
        ReadConfig.uploaddir = uploaddir;
    }

    public static String getPdbSeqresFastaFile() {
        return pdbSeqresFastaFile;
    }

    public static void setPdbSeqresFastaFile(String pdbSeqresFastaFile) {
        ReadConfig.pdbSeqresFastaFile = pdbSeqresFastaFile;
    }

    public static String getBlastParaThreads() {
        return blastParaThreads;
    }

    public static void setBlastParaThreads(String blastParaThreads) {
        ReadConfig.blastParaThreads = blastParaThreads;
    }

    public static String getGnApiEnsemblUrl() {
        return gnApiEnsemblUrl;
    }

    public static void setGnApiEnsemblUrl(String gnApiEnsemblUrl) {
        ReadConfig.gnApiEnsemblUrl = gnApiEnsemblUrl;
    }

    public static String getGnApiGnUrl() {
        return gnApiGnUrl;
    }

    public static void setGnApiGnUrl(String gnApiGnUrl) {
        ReadConfig.gnApiGnUrl = gnApiGnUrl;
    }

    public static String getBlastEvalue() {
        return blastEvalue;
    }

    public static void setBlastEvalue(String blastEvalue) {
        ReadConfig.blastEvalue = blastEvalue;
    }

    public static String getBlastWordsize() {
        return blastWordsize;
    }

    public static void setBlastWordsize(String blastWordsize) {
        ReadConfig.blastWordsize = blastWordsize;
    }

    public static String getBlastGapopen() {
        return blastGapopen;
    }

    public static void setBlastGapopen(String blastGapopen) {
        ReadConfig.blastGapopen = blastGapopen;
    }

    public static String getBlastGapextend() {
        return blastGapextend;
    }

    public static void setBlastGapextend(String blastGapextend) {
        ReadConfig.blastGapextend = blastGapextend;
    }

    public static String getBlastMatrix() {
        return blastMatrix;
    }

    public static void setBlastMatrix(String blastMatrix) {
        ReadConfig.blastMatrix = blastMatrix;
    }

    public static String getBlastComp() {
        return blastComp;
    }

    public static void setBlastComp(String blastComp) {
        ReadConfig.blastComp = blastComp;
    }

    public static String getBlastThreshold() {
        return blastThreshold;
    }

    public static void setBlastThreshold(String blastThreshold) {
        ReadConfig.blastThreshold = blastThreshold;
    }

    public static String getBlastWindowsize() {
        return blastWindowsize;
    }

    public static void setBlastWindowsize(String blastWindowsize) {
        ReadConfig.blastWindowsize = blastWindowsize;
    }

	public static String getGnApiGnSNPUrl() {
		return gnApiGnSNPUrl;
	}

	public static void setGnApiGnSNPUrl(String gnApiGnSNPUrl) {
		ReadConfig.gnApiGnSNPUrl = gnApiGnSNPUrl;
	}

}
