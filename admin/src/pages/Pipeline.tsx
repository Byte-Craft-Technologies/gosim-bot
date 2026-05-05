import React, { useEffect, useRef, useState } from 'react';
import { Layers, X, ExternalLink, Sparkles } from 'lucide-react';
import { getDocuments } from '@/services/documentService';
import DocumentManager from '@/pages/configuration/component/DocumentManager';

const Pipeline: React.FC = () => {
  const prevIndexed = useRef<Set<string>>(new Set());
  const [showReadyBanner, setShowReadyBanner] = useState(false);

  useEffect(() => {
    const prev = document.title;
    document.title = 'Gosim Bot - Pipeline';
    return () => { document.title = prev; };
  }, []);

  useEffect(() => {
    const poll = async () => {
      try {
        const docs = await getDocuments();
        const currentIndexed = new Set(
          docs.filter(d => d.status === 'INDEXED').map(d => d.documentId)
        );
        const isFirstPoll = prevIndexed.current.size === 0 && docs.length > 0;
        const newlyIndexed = [...currentIndexed].filter(id => !prevIndexed.current.has(id));
        if (!isFirstPoll && newlyIndexed.length > 0) setShowReadyBanner(true);
        prevIndexed.current = currentIndexed;
      } catch { /* ignore */ }
    };
    poll();
    const id = setInterval(poll, 4_000);
    return () => clearInterval(id);
  }, []);

  const openPreview = () => {
    const botId = (import.meta.env.VITE_DEFAULT_BOT_ID as string) || '';
    window.open(`/preview?botId=${encodeURIComponent(botId)}&theme=blue`, '_blank');
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-50 via-blue-50/30 to-indigo-50/50">
      <header className="sticky top-0 z-40 bg-white/80 backdrop-blur-xl border-b border-white/20 shadow-sm">
        <div className="max-w-4xl mx-auto px-4 md:px-6 h-16 flex items-center gap-4">
          <div className="flex items-center gap-3 flex-1">
            <div className="p-2 bg-blue-500/10 rounded-xl">
              <Layers className="w-5 h-5 text-blue-600" />
            </div>
            <div>
              <h1 className="text-lg font-semibold text-gray-900 leading-none">Pipeline</h1>
              <p className="text-xs text-gray-400 mt-0.5">Gestion des sources de données</p>
            </div>
          </div>
          <button
            onClick={openPreview}
            className="flex items-center gap-2 bg-blue-600 hover:bg-blue-700 text-white rounded-xl text-sm px-4 py-2 shadow-lg shadow-blue-500/20 transition-colors"
          >
            <ExternalLink className="w-4 h-4" />
            <span className="hidden sm:inline">Tester le chatbot</span>
            <span className="sm:hidden">Tester</span>
          </button>
        </div>
      </header>

      {showReadyBanner && (
        <div className="bg-gradient-to-r from-green-500 to-emerald-600 text-white">
          <div className="max-w-4xl mx-auto px-4 md:px-6 py-3 flex flex-col sm:flex-row items-center justify-between gap-3">
            <div className="flex items-center gap-2 text-sm font-medium">
              <Sparkles className="w-4 h-4 shrink-0" />
              Document indexé avec succès ! Votre chatbot est prêt à être testé.
            </div>
            <div className="flex items-center gap-2 shrink-0">
              <button
                onClick={openPreview}
                className="bg-white text-green-700 hover:bg-green-50 text-sm font-semibold px-4 py-1.5 rounded-lg transition-colors flex items-center gap-1.5"
              >
                <ExternalLink className="w-3.5 h-3.5" />
                Ouvrir l'aperçu
              </button>
              <button
                onClick={() => setShowReadyBanner(false)}
                className="p-1 rounded hover:bg-white/20 transition-colors"
                aria-label="Fermer"
              >
                <X className="w-4 h-4" />
              </button>
            </div>
          </div>
        </div>
      )}

      <main className="max-w-4xl mx-auto px-4 md:px-6 py-8">
        <DocumentManager />
      </main>
    </div>
  );
};

export default Pipeline;
