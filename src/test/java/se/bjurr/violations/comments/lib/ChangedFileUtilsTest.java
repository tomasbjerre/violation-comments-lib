package se.bjurr.violations.comments.lib;

import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;
import static se.bjurr.violations.lib.model.Violation.violationBuilder;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import se.bjurr.violations.comments.lib.model.ChangedFile;
import se.bjurr.violations.lib.model.SEVERITY;
import se.bjurr.violations.lib.model.Violation;

class ChangedFileUtilsTest {

  private static Violation violationOnFile(final String file) {
    return violationBuilder()
        .setParser(se.bjurr.violations.lib.reports.Parser.PMD)
        .setFile(file)
        .setStartLine(1)
        .setSeverity(SEVERITY.ERROR)
        .setMessage("message")
        .build();
  }

  @Test
  void thatAFileIsNotConfusedWithAnotherFileSharingOnlyAFilenameSuffix() {
    // Issue jenkinsci/violation-comments-to-github-plugin#33: a violation reported against
    // "file.py" must not match a changed file "folder1/folder2/some_file.py", even though
    // "some_file.py" literally ends with the string "file.py" with no path separator in between.
    final List<ChangedFile> changedFiles =
        asList(new ChangedFile("folder1/folder2/some_file.py", emptyList()));
    final Violation violation = violationOnFile("file.py");

    final Optional<ChangedFile> actual = ChangedFileUtils.findChangedFile(changedFiles, violation);

    assertThat(actual).isEmpty();
  }

  @Test
  void thatAFileMatchesAChangedFileOnAPathSegmentBoundary() {
    final List<ChangedFile> changedFiles =
        asList(new ChangedFile("folder1/folder2/file.py", emptyList()));
    final Violation violation = violationOnFile("file.py");

    final Optional<ChangedFile> actual = ChangedFileUtils.findChangedFile(changedFiles, violation);

    assertThat(actual).isPresent();
    assertThat(actual.get().getFilename()).isEqualTo("folder1/folder2/file.py");
  }

  @Test
  void thatAnExactFilenameMatchIsFound() {
    final List<ChangedFile> changedFiles = asList(new ChangedFile("file.py", emptyList()));
    final Violation violation = violationOnFile("file.py");

    final Optional<ChangedFile> actual = ChangedFileUtils.findChangedFile(changedFiles, violation);

    assertThat(actual).isPresent();
  }

  @Test
  void thatTheReverseDirectionIsAlsoProtectedFromFalseSuffixMatches() {
    final List<ChangedFile> changedFiles = asList(new ChangedFile("file.py", emptyList()));
    final Violation violation = violationOnFile("/abs/path/some_file.py");

    final Optional<ChangedFile> actual = ChangedFileUtils.findChangedFile(changedFiles, violation);

    assertThat(actual).isEmpty();
  }
}
