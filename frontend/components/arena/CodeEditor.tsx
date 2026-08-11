"use client";

import Editor from "@monaco-editor/react";
import { supportedLanguages } from "@/lib/schemas";

interface CodeEditorProps {
  language: string;
  onLanguageChange: (language: string) => void;
  value: string;
  onChange: (value: string) => void;
}

export function CodeEditor({ language, onLanguageChange, value, onChange }: CodeEditorProps) {
  const monacoId = supportedLanguages.find((l) => l.id === language)?.monacoId ?? "plaintext";

  return (
    <div className="flex h-full flex-col overflow-hidden rounded-xl border border-border-subtle">
      <div className="flex items-center justify-between border-b border-border-subtle bg-surface-raised px-3 py-2">
        <select
          value={language}
          onChange={(e) => onLanguageChange(e.target.value)}
          className="rounded-md border border-border-subtle bg-surface px-2 py-1 font-mono text-xs text-text-primary focus:border-accent focus:outline-none"
        >
          {supportedLanguages.map((lang) => (
            <option key={lang.id} value={lang.id}>
              {lang.label}
            </option>
          ))}
        </select>
        <span className="font-mono text-[11px] text-text-faint">autosave off &middot; MVP</span>
      </div>
      <div className="flex-1">
        <Editor
          theme="vs-dark"
          language={monacoId}
          value={value}
          onChange={(v) => onChange(v ?? "")}
          options={{
            fontFamily: "var(--font-jbmono)",
            fontSize: 13,
            minimap: { enabled: false },
            padding: { top: 16 },
            scrollBeyondLastLine: false,
            automaticLayout: true,
          }}
        />
      </div>
    </div>
  );
}
