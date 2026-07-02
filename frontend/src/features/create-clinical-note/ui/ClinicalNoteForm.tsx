import { useRef, useState, type FormEvent } from "react";
import { ApiError } from "@/shared/api";
import { useToast, ErrorAlert, Field, Select, TextArea, TextInput } from "@/shared/ui";
import { IconPlus, IconFile } from "@/shared/ui/icons";
import { hoyISO } from "@/shared/lib";
import { historiasApi } from "@/entities/clinical-history";
import { estudiosApi, TIPOS_ESTUDIO, tipoEstudioLabel, type TipoEstudio } from "@/entities/study";
import { informesApi } from "@/entities/report";

/**
 * Formulario para que el médico cargue un nuevo registro en la historia
 * clínica del paciente seleccionado.
 *
 * Soporta dos modos:
 *  - INFORME: nota de evolución / observaciones del profesional.
 *  - ESTUDIO: estudio diagnóstico (tipo + fecha + PDF opcional). Si se
 *    adjunta archivo, primero se crea el estudio y luego se sube el PDF
 *    asociado (el backend valida tipo y tamaño).
 *
 * Si el paciente todavía no tiene historia clínica abierta, el componente
 * detecta ese caso y muestra primero un CTA para crearla antes de habilitar
 * la carga del registro.
 */
// Límite del backend: 10 MB y solo PDF.
const MAX_FILE_SIZE = 10 * 1024 * 1024;
const ACCEPTED_TYPE = "application/pdf";

type TipoRegistro = "INFORME" | "ESTUDIO";

function ahoraISO(): string {
  const d = new Date();
  const p = (n: number) => String(n).padStart(2, "0");
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}T${p(d.getHours())}:${p(d.getMinutes())}:${p(d.getSeconds())}`;
}

export function ClinicalNoteForm({
  pacienteId,
  historiaId,
  onSaved,
}: {
  pacienteId: number;
  historiaId: number | null;
  onSaved: () => void;
}) {
  const toast = useToast();
  const [tipo, setTipo] = useState<TipoRegistro>("INFORME");
  const [tipoEstudio, setTipoEstudio] = useState<TipoEstudio>("ELECTROCARDIOGRAMA");
  const [fecha, setFecha] = useState(hoyISO());
  const [contenido, setContenido] = useState("");
  const [archivo, setArchivo] = useState<File | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const fileInputRef = useRef<HTMLInputElement | null>(null);

  const onFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const f = e.target.files?.[0] ?? null;
    setError(null);
    if (!f) {
      setArchivo(null);
      return;
    }
    if (f.type !== ACCEPTED_TYPE) {
      setError("Solo se admiten archivos PDF.");
      e.target.value = "";
      return;
    }
    if (f.size > MAX_FILE_SIZE) {
      setError("El archivo supera el máximo permitido (10 MB).");
      e.target.value = "";
      return;
    }
    setArchivo(f);
  };

  // Si el paciente no tiene historia clínica abierta, se ofrece crearla.
  if (!historiaId) {
    const abrir = async () => {
      setBusy(true);
      try {
        await historiasApi.crearParaPaciente(pacienteId, {
          fechaCreacion: hoyISO(),
          observacionGeneral: "Historia clínica abierta por el profesional.",
        });
        toast.success("Historia clínica abierta");
        onSaved();
      } catch (err) {
        setError(err instanceof ApiError ? err.message : "No se pudo abrir la historia clínica.");
      } finally {
        setBusy(false);
      }
    };
    return (
      <div className="card card-pad">
        <h3 className="card-title mb-3"><IconPlus size={20} /> Nueva nota / estudio</h3>
        {error && <ErrorAlert message={error} />}
        <p className="mb-3.5 text-sm text-muted">
          Este paciente no tiene una historia clínica abierta.
        </p>
        <button className="btn btn-primary btn-block" onClick={abrir} disabled={busy}>
          {busy ? "Abriendo..." : "Abrir historia clínica"}
        </button>
      </div>
    );
  }

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    setError(null);
    setBusy(true);
    try {
      if (tipo === "ESTUDIO") {
        const creado = await estudiosApi.crearParaHistoria(historiaId, {
          tipoEstudio,
          fechaEstudio: fecha,
          observaciones: contenido || undefined,
          fechaCreacion: ahoraISO(),
        });
        // Si el médico adjuntó PDF, lo subimos asociado al estudio recién creado.
        if (archivo && creado.id) {
          await estudiosApi.subirArchivo(creado.id, archivo);
          toast.success("Estudio + PDF cargado", "Se agregó a la historia clínica con su archivo.");
        } else {
          toast.success("Estudio registrado", "Se agregó a la historia clínica.");
        }
      } else {
        await informesApi.crearParaHistoria(historiaId, {
          anotaciones: contenido || undefined,
          fechaEmision: ahoraISO(),
        });
        toast.success("Nota / informe registrado", "Se agregó a la historia clínica.");
      }
      setContenido("");
      setArchivo(null);
      if (fileInputRef.current) fileInputRef.current.value = "";
      onSaved();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "No se pudo guardar el registro.");
    } finally {
      setBusy(false);
    }
  };

  return (
    <form className="card card-pad" onSubmit={submit}>
      <h3 className="card-title mb-3.5"><IconPlus size={20} /> Nueva nota / estudio</h3>
      {error && <ErrorAlert message={error} />}

      <Field label="Tipo de registro">
        <Select value={tipo} onChange={(e) => setTipo(e.target.value as TipoRegistro)}>
          <option value="INFORME">Nota de evolución / Informe</option>
          <option value="ESTUDIO">Estudio diagnóstico</option>
        </Select>
      </Field>

      {tipo === "ESTUDIO" && (
        <>
          <Field label="Tipo de estudio" required>
            <Select value={tipoEstudio} onChange={(e) => setTipoEstudio(e.target.value as TipoEstudio)}>
              {TIPOS_ESTUDIO.map((t) => (
                <option key={t} value={t}>{tipoEstudioLabel[t]}</option>
              ))}
            </Select>
          </Field>
          <Field label="Fecha del estudio" required>
            <TextInput type="date" value={fecha} onChange={(e) => setFecha(e.target.value)} required />
          </Field>
          <Field label="Archivo PDF (opcional, máx 10 MB)" hint={archivo ? archivo.name : undefined}>
            <input
              ref={fileInputRef}
              type="file"
              accept="application/pdf"
              onChange={onFileChange}
              className="input p-2 text-sm file:mr-3 file:rounded-sm file:border-0 file:bg-primary-light file:px-3 file:py-1.5 file:text-primary-dark hover:file:bg-primary-100"
            />
          </Field>
          {archivo && (
            <p className="mb-3 flex items-center gap-2 text-xs text-text-muted">
              <IconFile size={14} /> {archivo.name} · {(archivo.size / 1024).toFixed(0)} KB
            </p>
          )}
        </>
      )}

      <Field label={tipo === "ESTUDIO" ? "Observaciones" : "Contenido / observaciones"}>
        <TextArea
          placeholder="Escribí aquí los detalles de la consulta..."
          value={contenido}
          onChange={(e) => setContenido(e.target.value)}
          style={{ minHeight: 120 }}
        />
      </Field>

      <button className="btn btn-primary btn-block" type="submit" disabled={busy}>
        {busy ? "Guardando..." : "Guardar registro"}
      </button>
    </form>
  );
}
