#!/usr/bin/env bash
set -euo pipefail

if [ "$#" -lt 2 ]; then
  echo "Usage: $0 <target-android-project-dir> <base-package> [--ui-helpers] [--detekt]"
  echo "Example: $0 /path/to/MyApp com.example.myapp --ui-helpers --detekt"
  exit 1
fi

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
TARGET_ROOT="$(cd "$1" && pwd)"
BASE_PACKAGE="$2"
shift 2

INCLUDE_UI=0
INCLUDE_DETEKT=0
for arg in "$@"; do
  case "$arg" in
    --ui-helpers) INCLUDE_UI=1 ;;
    --detekt) INCLUDE_DETEKT=1 ;;
  esac
done

PKG_PATH="${BASE_PACKAGE//./\/}"
MAIN_JAVA="$TARGET_ROOT/app/src/main/java/$PKG_PATH"
TEST_JAVA="$TARGET_ROOT/app/src/test/java/$PKG_PATH"

copy_template() {
  local src="$1"
  local dst="$2"
  mkdir -p "$(dirname "$dst")"
  sed "s/dev\.mshajkarami/$BASE_PACKAGE/g" "$src" > "$dst"
  echo "  [+] Imported: $dst"
}

echo "Importing Android MVI & Clean Architecture rules into: $TARGET_ROOT"

cp "$REPO_ROOT/AGENTS.md" "$TARGET_ROOT/AGENTS.md"
echo "  [+] Imported: $TARGET_ROOT/AGENTS.md"

copy_template "$REPO_ROOT/templates/mvi/MviContract.kt" "$MAIN_JAVA/core/mvi/MviContract.kt"
copy_template "$REPO_ROOT/templates/mvi/BaseMviViewModel.kt" "$MAIN_JAVA/core/mvi/BaseMviViewModel.kt"
copy_template "$REPO_ROOT/templates/tests/ArchitectureRulesTest.kt" "$TEST_JAVA/architecture/ArchitectureRulesTest.kt"

if [ "$INCLUDE_UI" -eq 1 ]; then
  copy_template "$REPO_ROOT/templates/ui/ForceDarkGuard.kt" "$MAIN_JAVA/utils/ForceDarkGuard.kt"
  copy_template "$REPO_ROOT/templates/ui/PersianLocaleHelper.kt" "$MAIN_JAVA/utils/PersianLocaleHelper.kt"
  copy_template "$REPO_ROOT/templates/ui/RtlMotionDirection.kt" "$MAIN_JAVA/domain/motion/RtlMotionDirection.kt"
  copy_template "$REPO_ROOT/templates/ui/RtlMotionSpec.kt" "$MAIN_JAVA/presentation/ui/motion/RtlMotionSpec.kt"
fi

if [ "$INCLUDE_DETEKT" -eq 1 ]; then
  mkdir -p "$TARGET_ROOT/config/detekt"
  cp "$REPO_ROOT/detekt/detekt.yml" "$TARGET_ROOT/config/detekt/detekt.yml"
  echo "  [+] Imported: $TARGET_ROOT/config/detekt/detekt.yml"
fi

echo ""
echo "Done! Run './gradlew :app:testDebugUnitTest --no-daemon' in $TARGET_ROOT to verify."
echo "Reminder: Exclude AGENTS.md before packaging source code for external client handover."
