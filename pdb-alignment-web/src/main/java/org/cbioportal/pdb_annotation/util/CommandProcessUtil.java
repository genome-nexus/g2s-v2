package org.cbioportal.pdb_annotation.util;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.apache.commons.io.FileUtils;
import org.apache.log4j.Logger;
import org.cbioportal.pdb_annotation.web.models.InputSequence;

/**
 * Command Utils for dealing with the processes invoked by JAVA
 *
 * @author Juexin Wang
 *
 */
public class CommandProcessUtil {
    final static Logger log = Logger.getLogger(CommandProcessUtil.class);

    /**
     * Log a failed process's stderr, which was redirected to errorFile.
     */
    private void outputProcessError(File errorFile, int shellReturnCode, String commandName) {
        if (shellReturnCode == 0) {
            return;
        }
        String errorInfo = "";
        try {
            if (errorFile.exists()) {
                errorInfo = FileUtils.readFileToString(errorFile);
            }
        } catch (Exception ex) {
            errorInfo = "(could not read stderr: " + ex.getMessage() + ")";
        }
        log.error("[Process] Process Error in " + commandName + " (exit " + shellReturnCode + "): " + errorInfo);
    }

    /**
     * Check the parameters of the command
     *
     * @param commandName
     * @param paralist
     */
    private void checkCommandParam(String commandName, ArrayList<String> paralist) {
        boolean checkFlag = true;
        switch (commandName) {
        case "wget":
            if (paralist.size() != 2) {
                checkFlag = false;
            }
            break;
        case "gunzip":
            if (paralist.size() != 2) {
                checkFlag = false;
            }
            break;
        case "gzip":
            if (paralist.size() != 1) {
                checkFlag = false;
            }
            break;
        case "makeblastdb":
            if (paralist.size() != 2) {
                checkFlag = false;
            }
            break;
        case "blastp":
            if (paralist.size() != 3) {
                checkFlag = false;
            }
            break;
        case "mysql":
            if (paralist.size() != 1) {
                checkFlag = false;
            }
            break;
        case "rsync":
            if (paralist.size() != 1) {
                checkFlag = false;
            }
            break;
        case "rm":
            if (paralist.size() != 1) {
                checkFlag = false;
            }
            break;
        default:
            log.error("[SHELL] Command " + commandName + " does not support now");
            break;
        }
        if (!checkFlag) {
            log.error("[SHELL] Fatal Error: Parameters for " + commandName + " does not make sense, please check.");
            throw new RuntimeException("[SHELL] Invalid parameters for command " + commandName);
        }
    }

    /**
     * main entrance of running command in shell
     *
     * @param commandName
     * @param paralist
     * @param inputsequence
     * @return
     */
    public int runCommand(String commandName, ArrayList<String> paralist, InputSequence inputsequence) {
        int shellReturnCode = 0;
        try {
            checkCommandParam(commandName, paralist);

            if ("rm".equals(commandName)) {
                // Delete in-process instead of shelling out to a "rm" binary that may
                // not exist on PATH on Windows.
                log.info("[SHELL] Deleting " + paralist.get(0));
                FileUtils.deleteQuietly(new File(paralist.get(0)));
                return 0;
            }

            ProcessBuilder pb = null;
            switch (commandName) {
            case "blastp":
                log.info("[BLAST] Running blastp command query " + paralist.get(0) + "...");
                pb = new ProcessBuilder(
                        makeBlastPCommand(paralist.get(0), paralist.get(1), paralist.get(2), inputsequence));
                break;
            default:
                log.error("[SHELL] Command " + commandName + " does not support now");
                break;
            }
            // Send stderr to a file next to the output instead of an unread
            // pipe: a process that writes more than the OS pipe buffer to an
            // unread stderr blocks forever. stdout is unused (-out file).
            File errorFile = new File(paralist.get(1) + ".stderr");
            pb.redirectErrorStream(true);
            pb.redirectOutput(errorFile);
            Process pc = pb.start();
            long timeoutSeconds = ReadConfig.blastTimeoutSeconds;
            if (!pc.waitFor(timeoutSeconds, TimeUnit.SECONDS)) {
                pc.destroyForcibly();
                log.error("[SHELL] Command " + commandName + " timed out after " + timeoutSeconds + "s, killed");
                return -1;
            }
            shellReturnCode = pc.exitValue();
            outputProcessError(errorFile, shellReturnCode, commandName);
            log.info("[SHELL] Command " + commandName + " completed");
        } catch (RuntimeException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("[SHELL] Fatal Error: Could not successfully process command " + commandName);
            log.error(ex.getMessage());
            ex.printStackTrace();
            throw new RuntimeException("[SHELL] Command " + commandName + " failed", ex);
        }
        return shellReturnCode;
    }

    /**
     * Helper Function for building the following command : blastp -db
     * pdb_seqres.db -query Homo_sapiens.GRCh38.pep.all.fa -word_size 11 -evalue
     * 1e-60 -num_threads 6 -outfmt 5 -out pdb_seqres.xml
     *
     * @return A List of command arguments for the processbuilder
     */
    private List<String> makeBlastPCommand(String queryFilename, String outFilename, String dbFilename,
            InputSequence inputsequence) {
        List<String> list = new ArrayList<String>();
        list.add(ReadConfig.blastp);
        list.add("-db");
        list.add(dbFilename);
        list.add("-query");
        list.add(queryFilename);

        // parameters from the form
        list.add("-evalue");
        list.add(inputsequence.getEvalue());
        list.add("-word_size");
        list.add(inputsequence.getWord_size());
        list.add("-gapopen");
        list.add(inputsequence.getGapopen());
        list.add("-gapextend");
        list.add(inputsequence.getGapextend());
        list.add("-matrix");
        list.add(inputsequence.getMatrix());
        list.add("-comp_based_stats");
        list.add(inputsequence.getComp_based_stats());
        list.add("-threshold");
        list.add(inputsequence.getThreshold());
        list.add("-window_size");
        list.add(inputsequence.getWindow_size());
        list.add("-num_threads");
        list.add(ReadConfig.blastParaThreads);
        list.add("-outfmt");
        list.add("5");
        list.add("-out");
        list.add(outFilename);
        return list;
    }

}
