#!/usr/bin/python3 -I
"""Salva a chave exclusiva do Teclado; não consulta a API nem inicia serviços."""

import fcntl
import getpass
import os
from pathlib import Path
import re
import resource
import stat
import sys
import tempfile
import warnings


CONFIG_DIR = Path("/etc/teclado-ia")
CREDENTIAL_FILE = "openai.env"


class SetupError(Exception):
    pass


def configure() -> None:
    if os.geteuid() != 0:
        raise SetupError("Execute com sudo: sudo /usr/local/sbin/teclado-configurar-openai")
    if not sys.stdin.isatty():
        raise SetupError("Execute diretamente em um terminal interativo, sem pipe ou redirecionamento.")

    os.umask(0o077)
    resource.setrlimit(resource.RLIMIT_CORE, (0, 0))
    CONFIG_DIR.mkdir(mode=0o700, exist_ok=True)
    directory = os.open(CONFIG_DIR, os.O_RDONLY | os.O_DIRECTORY | os.O_NOFOLLOW)
    temporary = None
    try:
        info = os.fstat(directory)
        if info.st_uid != 0:
            raise SetupError("O diretório de configuração precisa pertencer ao root.")
        os.fchmod(directory, 0o700)
        try:
            fcntl.flock(directory, fcntl.LOCK_EX | fcntl.LOCK_NB)
        except BlockingIOError:
            raise SetupError("Já existe outra configuração em andamento.") from None

        destination = CONFIG_DIR / CREDENTIAL_FILE
        try:
            existing = os.stat(CREDENTIAL_FILE, dir_fd=directory, follow_symlinks=False)
        except FileNotFoundError:
            existing = None
        if existing is not None:
            if not stat.S_ISREG(existing.st_mode) or existing.st_uid != 0:
                raise SetupError("Destino recusado: precisa ser um arquivo regular pertencente ao root.")
            confirmation = input(f"Já existe {destination}. Digite SUBSTITUIR para trocar esse arquivo: ")
            if confirmation.strip() != "SUBSTITUIR":
                print("Cancelado. O arquivo existente foi preservado.")
                return

        print(f"A chave será salva somente em {destination}.", flush=True)
        with warnings.catch_warnings():
            warnings.simplefilter("error", getpass.GetPassWarning)
            key = getpass.getpass("Cole a chave OpenAI e pressione Enter (entrada oculta): ").strip()
        if not re.fullmatch(r"sk-[A-Za-z0-9_-]{16,1024}", key):
            raise SetupError("Formato não reconhecido. Cole somente a chave completa; nenhum arquivo de chave foi alterado.")

        descriptor, temporary = tempfile.mkstemp(prefix=".openai-", dir=CONFIG_DIR)
        with os.fdopen(descriptor, "w", encoding="ascii", newline="\n") as output:
            os.fchmod(output.fileno(), 0o600)
            os.fchown(output.fileno(), 0, 0)
            output.write(f"OPENAI_API_KEY={key}\n")
            output.flush()
            os.fsync(output.fileno())
        os.replace(temporary, destination)
        temporary = None
        os.fsync(directory)
        print(f"Chave salva em {destination} (root:root, permissão 600).")
        print("Nenhum serviço foi iniciado e a autenticação na OpenAI ainda não foi testada.")
    finally:
        if temporary is not None:
            Path(temporary).unlink(missing_ok=True)
        os.close(directory)


def main() -> int:
    if sys.argv[1:] in (["--help"], ["-h"]):
        print("Uso: sudo /usr/local/sbin/teclado-configurar-openai")
        print(f"Destino: {CONFIG_DIR / CREDENTIAL_FILE}; entrada oculta, arquivo root:root 600.")
        print("A chave deve ser colada no prompt; não é aceita como argumento.")
        return 0
    if len(sys.argv) != 1:
        print("Não passe a chave como argumento. Execute sem argumentos.", file=sys.stderr)
        return 2
    try:
        configure()
        return 0
    except (KeyboardInterrupt, EOFError):
        print("\nConfiguração interrompida.", file=sys.stderr)
        return 130
    except getpass.GetPassWarning:
        print("Entrada oculta indisponível. Nenhuma chave foi gravada.", file=sys.stderr)
        return 1
    except SetupError as error:
        print(str(error), file=sys.stderr)
        return 1
    except OSError:
        print("Não foi possível gravar ou confirmar a configuração. Verifique permissões e espaço em disco.", file=sys.stderr)
        return 1


if __name__ == "__main__":
    sys.exit(main())
