package se.bjurr.violations.comments.lib;

import static java.util.Optional.empty;
import static java.util.Optional.ofNullable;

import java.util.List;
import java.util.Optional;
import se.bjurr.violations.comments.lib.model.ChangedFile;
import se.bjurr.violations.lib.model.Violation;

public final class ChangedFileUtils {

  private ChangedFileUtils() {}

  /**
   * When creating comment, the call should use the file as it is specified by the comments
   * provider. Not the one specified by the {@link Violation}. The one in the {@link Violation} may
   * not be recognized. <br>
   * <br>
   * Here we make a guess on which file in the {@link CommentsProvider} to use.
   */
  static Optional<ChangedFile> findChangedFile(
      final List<ChangedFile> files, final Violation violation) {
    for (final ChangedFile providerFile : files) {
      String violationFile = violation.getFile();
      String fileFile = providerFile.getFilename();
      if (endsWithPathSegment(violationFile, fileFile)
          || endsWithPathSegment(fileFile, violationFile)) {
        return ofNullable(providerFile);
      }
    }
    return empty();
  }

  /**
   * Like {@link String#endsWith(String)}, but requires the match to start on a path-segment
   * boundary. Without this, a plain {@code endsWith} on {@code "some_file.py"} and {@code
   * "file.py"} matches even though they are different files, because {@code "file.py"} is a literal
   * suffix of {@code "some_file.py"} with no path separator between them.
   */
  private static boolean endsWithPathSegment(final String longer, final String shorter) {
    if (!longer.endsWith(shorter)) {
      return false;
    }
    final int boundaryIndex = longer.length() - shorter.length();
    if (boundaryIndex == 0) {
      return true;
    }
    final char boundaryChar = longer.charAt(boundaryIndex - 1);
    return boundaryChar == '/' || boundaryChar == '\\';
  }
}
