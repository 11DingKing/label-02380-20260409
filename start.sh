#!/usr/bin/env bash
# ============================================================
# 飞行棋 (Ludo Game) 一键启动脚本
# 兼容 macOS / Linux / Windows (Git Bash, MSYS2, WSL)
# 自动检测并安装 Java 17+ 和 Maven 3.8+
#
# 用法:
#   ./start.sh                缺依赖时直接自动安装
#   ./start.sh --confirm      缺依赖时先询问再安装
#   ./start.sh --skip-install 仅检测环境，缺依赖时报错退出
# ============================================================

set -e

INSTALL_MODE="auto"
for arg in "$@"; do
    case "$arg" in
        --skip-install) INSTALL_MODE="skip" ;;
        --confirm)      INSTALL_MODE="confirm" ;;
    esac
done

# ---------- 颜色输出 (兼容无色终端) ----------
if [ -t 1 ] && command -v tput &>/dev/null && [ "$(tput colors 2>/dev/null || echo 0)" -ge 8 ]; then
    RED='\033[0;31m'; GREEN='\033[0;32m'; YELLOW='\033[1;33m'; BLUE='\033[0;34m'; NC='\033[0m'
else
    RED=''; GREEN=''; YELLOW=''; BLUE=''; NC=''
fi

info()  { printf '%b\n' "${BLUE}[INFO]${NC}  $*"; }
ok()    { printf '%b\n' "${GREEN}[OK]${NC}    $*"; }
warn()  { printf '%b\n' "${YELLOW}[WARN]${NC}  $*"; }
fail()  { printf '%b\n' "${RED}[ERROR]${NC} $*" >&2; exit 1; }

# ---------- 安装前确认 ----------
before_install() {
    local pkg="$1"
    case "$INSTALL_MODE" in
        skip)
            fail "$pkg 未安装。使用 --skip-install 模式，不会自动安装。请手动安装后重试。"
            ;;
        confirm)
            printf '\n%b\n' "${YELLOW}即将安装 $pkg，可能需要管理员权限(sudo)。${NC}"
            printf '是否继续？[Y/n] '
            local answer
            if read -r answer </dev/tty 2>/dev/null; then
                :
            else
                answer="y"
            fi
            case "$answer" in
                [nN]*) fail "用户取消安装。请手动安装 $pkg 后重试。" ;;
            esac
            ;;
        auto)
            info "正在自动安装 $pkg ..."
            ;;
    esac
}

# ---------- 操作系统检测 ----------
detect_os() {
    case "$(uname -s)" in
        Darwin*)                OS="mac"   ;;
        Linux*)                 OS="linux" ;;
        CYGWIN*|MINGW*|MSYS*)  OS="win"   ;;
        *)                      OS="unknown" ;;
    esac

    # WSL 检测
    IS_WSL=false
    if [ "$OS" = "linux" ] && [ -f /proc/version ]; then
        if grep -qi 'microsoft\|wsl' /proc/version 2>/dev/null; then
            IS_WSL=true
        fi
    fi

    if [ "$IS_WSL" = true ]; then
        info "检测到操作系统: Linux (WSL on Windows)"
    else
        info "检测到操作系统: $OS ($(uname -s))"
    fi
}

# ---------- 工具函数 ----------
has_cmd() { command -v "$1" >/dev/null 2>&1; }

# 版本比较: version_ge "3.9.1" "3.8.0" → true
version_ge() {
    local IFS=.
    local i v1=($1) v2=($2)
    for ((i = 0; i < ${#v2[@]}; i++)); do
        local a="${v1[$i]:-0}"
        local b="${v2[$i]:-0}"
        if [ "$a" -gt "$b" ] 2>/dev/null; then return 0; fi
        if [ "$a" -lt "$b" ] 2>/dev/null; then return 1; fi
    done
    return 0
}

# ---------- 包管理器检测 ----------
detect_package_manager() {
    PKG_MGR="none"
    case "$OS" in
        mac)
            has_cmd brew && PKG_MGR="brew"
            ;;
        win)
            if   has_cmd choco;  then PKG_MGR="choco"
            elif has_cmd winget; then PKG_MGR="winget"
            elif has_cmd scoop;  then PKG_MGR="scoop"
            fi
            ;;
        linux)
            if   has_cmd apt-get; then PKG_MGR="apt"
            elif has_cmd dnf;     then PKG_MGR="dnf"
            elif has_cmd yum;     then PKG_MGR="yum"
            elif has_cmd pacman;  then PKG_MGR="pacman"
            elif has_cmd zypper;  then PKG_MGR="zypper"
            elif has_cmd apk;     then PKG_MGR="apk"
            fi
            ;;
    esac
    if [ "$PKG_MGR" != "none" ]; then
        info "包管理器: $PKG_MGR"
    fi
}

# ---------- Homebrew 安装 (macOS) ----------
ensure_homebrew() {
    if has_cmd brew; then return 0; fi
    before_install "Homebrew (macOS 包管理器)"
    info "正在安装 Homebrew..."
    /bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)" </dev/null
    # Apple Silicon
    if [ -f /opt/homebrew/bin/brew ]; then
        eval "$(/opt/homebrew/bin/brew shellenv)"
    # Intel Mac
    elif [ -f /usr/local/bin/brew ]; then
        eval "$(/usr/local/bin/brew shellenv)"
    fi
    has_cmd brew || fail "Homebrew 安装失败，请手动安装: https://brew.sh"
    PKG_MGR="brew"
    ok "Homebrew 安装完成"
}

# ---------- Java ----------
get_java_major() {
    local raw
    raw=$("$1" -version 2>&1 | head -1)
    # 匹配 "17.0.1", "1.8.0_xxx" 等格式
    local ver
    ver=$(printf '%s' "$raw" | sed -E 's/.*"([0-9]+)(\.[0-9]+)*.*/\1/')
    printf '%s' "$ver"
}

check_java() {
    info "检查 Java 环境..."

    # 优先 JAVA_HOME
    if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/java" ]; then
        local ver
        ver=$(get_java_major "$JAVA_HOME/bin/java")
        if [ -n "$ver" ] && [ "$ver" -ge 17 ] 2>/dev/null; then
            ok "Java $ver (JAVA_HOME=$JAVA_HOME)"
            return 0
        fi
    fi

    # PATH 中的 java
    if has_cmd java; then
        local ver
        ver=$(get_java_major java)
        if [ -n "$ver" ] && [ "$ver" -ge 17 ] 2>/dev/null; then
            ok "Java $ver ($(command -v java))"
            return 0
        elif [ -n "$ver" ]; then
            warn "检测到 Java $ver，需要 17+"
        fi
    fi

    return 1
}

install_java() {
    before_install "Java 17 (OpenJDK)"

    case "$OS" in
        mac)
            ensure_homebrew
            brew install openjdk@17
            # 设置 JAVA_HOME 和 PATH
            local jdk_path=""
            if [ -d "/opt/homebrew/opt/openjdk@17" ]; then
                jdk_path="/opt/homebrew/opt/openjdk@17"
            elif [ -d "/usr/local/opt/openjdk@17" ]; then
                jdk_path="/usr/local/opt/openjdk@17"
            fi
            if [ -n "$jdk_path" ]; then
                sudo ln -sfn "$jdk_path/libexec/openjdk.jdk" /Library/Java/JavaVirtualMachines/openjdk-17.jdk 2>/dev/null || true
                export JAVA_HOME="$jdk_path"
                export PATH="$JAVA_HOME/bin:$PATH"
            fi
            ;;
        win)
            case "$PKG_MGR" in
                choco)  choco install temurin17 -y ;;
                winget) winget install EclipseAdoptium.Temurin.17.JDK --accept-source-agreements --accept-package-agreements ;;
                scoop)  scoop bucket add java 2>/dev/null || true; scoop install temurin17-jdk ;;
                *)      fail "未找到包管理器 (choco/winget/scoop)，请手动安装 Java 17:\n  https://adoptium.net/temurin/releases/" ;;
            esac
            ;;
        linux)
            case "$PKG_MGR" in
                apt)
                    sudo apt-get update -qq
                    sudo apt-get install -y -qq openjdk-17-jdk
                    ;;
                dnf)    sudo dnf install -y java-17-openjdk-devel ;;
                yum)    sudo yum install -y java-17-openjdk-devel ;;
                pacman) sudo pacman -Sy --noconfirm jdk17-openjdk ;;
                zypper) sudo zypper install -y java-17-openjdk-devel ;;
                apk)    sudo apk add --no-cache openjdk17 ;;
                *)      fail "未找到包管理器，请手动安装 Java 17:\n  https://adoptium.net/temurin/releases/" ;;
            esac
            ;;
        *)
            fail "不支持的操作系统，请手动安装 Java 17:\n  https://adoptium.net/temurin/releases/"
            ;;
    esac

    hash -r 2>/dev/null || true

    if ! check_java; then
        fail "Java 安装后仍无法检测到。请重新打开终端后再试，或手动安装:\n  https://adoptium.net/temurin/releases/"
    fi
}

# ---------- Maven ----------
get_mvn_version() {
    mvn --version 2>/dev/null | head -1 | sed -E 's/.*Maven ([0-9]+\.[0-9]+(\.[0-9]+)?).*/\1/'
}

check_maven() {
    info "检查 Maven 环境..."

    if has_cmd mvn; then
        local ver
        ver=$(get_mvn_version)
        if [ -n "$ver" ] && version_ge "$ver" "3.8.0"; then
            ok "Maven $ver ($(command -v mvn))"
            return 0
        elif [ -n "$ver" ]; then
            warn "检测到 Maven $ver，需要 3.8+"
        fi
    fi

    return 1
}

install_maven() {
    before_install "Maven (构建工具)"

    case "$OS" in
        mac)
            ensure_homebrew
            brew install maven
            ;;
        win)
            case "$PKG_MGR" in
                choco)  choco install maven -y ;;
                winget) winget install Apache.Maven --accept-source-agreements --accept-package-agreements ;;
                scoop)  scoop install maven ;;
                *)      fail "未找到包管理器 (choco/winget/scoop)，请手动安装 Maven:\n  https://maven.apache.org/download.cgi" ;;
            esac
            ;;
        linux)
            case "$PKG_MGR" in
                apt)
                    sudo apt-get update -qq
                    sudo apt-get install -y -qq maven
                    ;;
                dnf)    sudo dnf install -y maven ;;
                yum)    sudo yum install -y maven ;;
                pacman) sudo pacman -Sy --noconfirm maven ;;
                zypper) sudo zypper install -y maven ;;
                apk)    sudo apk add --no-cache maven ;;
                *)      fail "未找到包管理器，请手动安装 Maven:\n  https://maven.apache.org/download.cgi" ;;
            esac
            ;;
        *)
            fail "不支持的操作系统，请手动安装 Maven:\n  https://maven.apache.org/download.cgi"
            ;;
    esac

    hash -r 2>/dev/null || true

    if ! check_maven; then
        fail "Maven 安装后仍无法检测到。请重新打开终端后再试，或手动安装:\n  https://maven.apache.org/download.cgi"
    fi
}

# ---------- 构建与启动 ----------
build_and_run() {
    local SCRIPT_DIR
    SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
    local PROJECT_DIR="$SCRIPT_DIR/ludo-game"

    if [ ! -f "$PROJECT_DIR/pom.xml" ]; then
        fail "找不到 $PROJECT_DIR/pom.xml，请确认脚本在项目根目录下运行"
    fi

    # 图形环境检查 (Linux / WSL)
    if [ "$OS" = "linux" ]; then
        if [ -z "$DISPLAY" ] && [ -z "$WAYLAND_DISPLAY" ]; then
            warn "未检测到图形显示环境 (DISPLAY / WAYLAND_DISPLAY 未设置)"
            warn "飞行棋是 Swing GUI 桌面应用，需要图形环境才能运行"
            if [ "$IS_WSL" = true ]; then
                warn "WSL 用户请安装 WSLg 或 X Server (如 VcXsrv)，并设置 export DISPLAY=:0"
            else
                warn "SSH 用户请使用 X11 转发: ssh -X user@host"
            fi
        fi
    fi

    info "编译项目..."
    mvn -f "$PROJECT_DIR/pom.xml" clean package -DskipTests -q -B

    local JAR="$PROJECT_DIR/target/ludo-game-1.0.0.jar"
    if [ ! -f "$JAR" ]; then
        fail "构建产物不存在: $JAR"
    fi

    ok "编译成功"
    printf '\n'
    info "🎲 启动飞行棋..."
    printf '\n'
    java -jar "$JAR"
}

# ---------- 主流程 ----------
main() {
    printf '\n'
    printf '%b\n' "${GREEN}========================================${NC}"
    printf '%b\n' "${GREEN}   🎲 飞行棋 (Ludo Game) 启动脚本${NC}"
    printf '%b\n' "${GREEN}========================================${NC}"
    printf '\n'

    detect_os
    detect_package_manager

    check_java  || install_java
    check_maven || install_maven

    printf '\n'
    ok "环境检查通过"
    printf '\n'

    build_and_run
}

main "$@"
