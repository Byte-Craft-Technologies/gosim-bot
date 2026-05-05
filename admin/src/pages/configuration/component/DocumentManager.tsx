import React, { useState, useEffect } from 'react';
import {
  FileUp, FileText, CheckCircle2, AlertCircle, Loader2,
  Globe, File, Trash2, GitBranch, Link, TriangleAlert,
} from 'lucide-react';
import {
  uploadDocument, getDocuments, deleteDocument,
  submitWebsiteUrl, submitGitRepo, checkUrlScrapability,
  type DocumentResponse,
} from '@/services/documentService';

type SourceTab = 'file' | 'website' | 'git';

const uploadSteps = [
  'Envoi du document…',
  'Analyse du contenu…',
  'Extraction du texte…',
  'Découpage en segments…',
  'Indexation pour le chatbot…',
  'Presque terminé…',
];

const tabs: { id: SourceTab; label: string; icon: React.ElementType; activeClass: string; color: string }[] = [
  { id: 'file', label: 'Fichier', icon: FileUp, color: 'text-blue-600', activeClass: 'border-blue-600 text-blue-600 bg-blue-50' },
  { id: 'website', label: 'Site web', icon: Globe, color: 'text-orange-600', activeClass: 'border-orange-500 text-orange-600 bg-orange-50' },
  { id: 'git', label: 'Dépôt Git', icon: GitBranch, color: 'text-purple-600', activeClass: 'border-purple-600 text-purple-600 bg-purple-50' },
];

type Toast = { id: number; type: 'success' | 'error'; message: string };

const DocumentManager: React.FC = () => {
  const [activeTab, setActiveTab] = useState<SourceTab>('file');

  const [selectedFile, setSelectedFile] = useState<File | null>(null);
  const [isUploading, setIsUploading] = useState(false);
  const [uploadMessage, setUploadMessage] = useState('');

  const [websiteUrl, setWebsiteUrl] = useState('');
  const [isScrapingUrl, setIsScrapingUrl] = useState(false);
  const [urlCheck, setUrlCheck] = useState<{ scrapable: boolean; reason: string } | null>(null);
  const [isCheckingUrl, setIsCheckingUrl] = useState(false);

  const [gitUrl, setGitUrl] = useState('');
  const [isSubmittingGit, setIsSubmittingGit] = useState(false);

  const [documents, setDocuments] = useState<DocumentResponse[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [deleteConfirm, setDeleteConfirm] = useState<string | null>(null);
  const [toasts, setToasts] = useState<Toast[]>([]);

  const addToast = (type: 'success' | 'error', message: string) => {
    const id = Date.now();
    setToasts(prev => [...prev, { id, type, message }]);
    setTimeout(() => setToasts(prev => prev.filter(t => t.id !== id)), 4000);
  };

  useEffect(() => {
    if (!isUploading) { setUploadMessage(''); return; }
    let i = 0;
    setUploadMessage(uploadSteps[0]);
    const id = setInterval(() => {
      i++;
      if (i < uploadSteps.length) setUploadMessage(uploadSteps[i]);
    }, 5_000);
    return () => clearInterval(id);
  }, [isUploading]);

  useEffect(() => {
    setUrlCheck(null);
    if (!websiteUrl.trim().startsWith('http')) return;
    const timer = setTimeout(async () => {
      try {
        setIsCheckingUrl(true);
        setUrlCheck(await checkUrlScrapability(websiteUrl.trim()));
      } catch { setUrlCheck(null); }
      finally { setIsCheckingUrl(false); }
    }, 800);
    return () => clearTimeout(timer);
  }, [websiteUrl]);

  useEffect(() => { fetchDocuments(); }, []);

  useEffect(() => {
    const hasProcessing = documents.some(d => d.status === 'PENDING' || d.status === 'PROCESSING');
    if (!hasProcessing) return;
    const id = setInterval(refreshDocuments, 3_000);
    return () => clearInterval(id);
  }, [documents]);

  const fetchDocuments = async () => {
    try { setIsLoading(true); setDocuments(await getDocuments()); }
    catch { /* ignore */ }
    finally { setIsLoading(false); }
  };

  const refreshDocuments = async () => {
    try { setDocuments(await getDocuments()); } catch { /* ignore */ }
  };

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    if (e.target.files?.[0]) setSelectedFile(e.target.files[0]);
  };

  const handleUpload = async () => {
    if (!selectedFile) return;
    setIsUploading(true);
    const reader = new FileReader();
    reader.onload = async (event) => {
      try {
        await uploadDocument({
          documentBase64: event.target?.result as string,
          documentName: selectedFile.name,
          contentType: selectedFile.type,
        });
        addToast('success', 'Document chargé. Il sera traité sous peu.');
        setSelectedFile(null);
        const input = document.getElementById('file-upload') as HTMLInputElement;
        if (input) input.value = '';
        fetchDocuments();
      } catch {
        addToast('error', 'Impossible de charger le document.');
      } finally { setIsUploading(false); }
    };
    reader.readAsDataURL(selectedFile);
  };

  const handleWebsiteSubmit = async () => {
    const url = websiteUrl.trim();
    if (!url) return;
    try {
      setIsScrapingUrl(true);
      await submitWebsiteUrl(url);
      addToast('success', 'Site soumis au scraping. L\'indexation démarrera sous peu.');
      setWebsiteUrl('');
      fetchDocuments();
    } catch {
      addToast('error', 'Impossible de scraper ce site. Vérifiez l\'URL et réessayez.');
    } finally { setIsScrapingUrl(false); }
  };

  const handleGitSubmit = async () => {
    const url = gitUrl.trim();
    if (!url) return;
    try {
      setIsSubmittingGit(true);
      await submitGitRepo(url);
      addToast('success', 'Dépôt Git soumis. L\'indexation démarrera sous peu.');
      setGitUrl('');
      fetchDocuments();
    } catch {
      addToast('error', 'Impossible d\'indexer ce dépôt. Vérifiez que l\'URL est correcte et que le dépôt est public.');
    } finally { setIsSubmittingGit(false); }
  };

  const confirmDelete = async () => {
    if (!deleteConfirm) return;
    try {
      await deleteDocument(deleteConfirm);
      addToast('success', 'Document supprimé avec succès.');
      fetchDocuments();
    } catch {
      addToast('error', 'Impossible de supprimer le document.');
    } finally { setDeleteConfirm(null); }
  };

  const sourceIcon = (contentType: string) => {
    if (contentType === 'text/html') return <Globe className="w-6 h-6 text-orange-500" />;
    if (contentType === 'text/x-git') return <GitBranch className="w-6 h-6 text-purple-500" />;
    return <File className="w-6 h-6 text-blue-500" />;
  };

  const sourceBg = (contentType: string) => {
    if (contentType === 'text/html') return 'bg-orange-50';
    if (contentType === 'text/x-git') return 'bg-purple-50';
    return 'bg-blue-50';
  };

  const sourceLabel = (doc: DocumentResponse) => {
    if (doc.contentType === 'text/html') return 'Scraping';
    if (doc.contentType === 'text/x-git') return 'Git';
    return doc.size ? `${(doc.size / 1024).toFixed(1)} KB` : '–';
  };

  return (
    <div className="space-y-8">
      {/* Toast notifications */}
      <div className="fixed top-4 right-4 z-50 flex flex-col gap-2">
        {toasts.map(t => (
          <div
            key={t.id}
            className={`px-4 py-3 rounded-xl shadow-lg text-sm font-medium text-white transition-all ${
              t.type === 'success' ? 'bg-green-600' : 'bg-red-600'
            }`}
          >
            {t.message}
          </div>
        ))}
      </div>

      <div>
        <h2 className="text-2xl font-bold text-gray-900">Charger un document</h2>
        <p className="text-gray-500 mt-1">PDF, DOCX ou TXT jusqu'à 10 MB.</p>
      </div>

      {/* Source card with 3 tabs */}
      <div className="border-0 shadow-xl shadow-blue-500/5 bg-white/70 backdrop-blur-xl rounded-2xl md:rounded-3xl overflow-hidden">
        {/* Tab bar */}
        <div className="grid grid-cols-3 border-b border-gray-100">
          {tabs.map((tab) => {
            const Icon = tab.icon;
            const isActive = activeTab === tab.id;
            return (
              <button
                key={tab.id}
                onClick={() => setActiveTab(tab.id)}
                className={`flex flex-col sm:flex-row items-center justify-center gap-1 sm:gap-2 py-4 px-2 text-xs sm:text-sm font-medium border-b-2 transition-all duration-200 ${
                  isActive
                    ? tab.activeClass + ' border-b-2'
                    : 'border-transparent text-gray-400 hover:text-gray-600 hover:bg-gray-50'
                }`}
              >
                <Icon className={`w-4 h-4 sm:w-5 sm:h-5 shrink-0 ${isActive ? tab.color : 'text-gray-400'}`} />
                <span>{tab.label}</span>
              </button>
            );
          })}
        </div>

        {/* Tab content */}
        <div className="p-4 md:p-8">

          {/* Fichier */}
          {activeTab === 'file' && (
            <div className="max-w-md mx-auto text-center">
              <div className="border-2 border-dashed border-gray-200 rounded-2xl p-6 md:p-10 hover:border-blue-300 transition-colors mb-6">
                <input type="file" id="file-upload" className="hidden" onChange={handleFileChange} accept=".pdf,.docx,.txt" />
                <label htmlFor="file-upload" className="cursor-pointer">
                  <div className="bg-blue-50 w-14 h-14 rounded-full flex items-center justify-center mx-auto mb-4">
                    <FileText className="w-7 h-7 text-blue-500" />
                  </div>
                  <span className="block text-gray-900 font-medium mb-1 break-all">
                    {selectedFile ? selectedFile.name : 'Cliquez pour sélectionner un fichier'}
                  </span>
                  <span className="text-gray-400 text-sm">PDF, DOCX ou TXT jusqu'à 10 MB</span>
                </label>
              </div>
              <button
                onClick={handleUpload}
                disabled={!selectedFile || isUploading}
                className="w-full bg-blue-600 hover:bg-blue-700 disabled:opacity-50 text-white rounded-xl h-12 text-base font-medium shadow-lg shadow-blue-500/20 transition-colors flex items-center justify-center gap-2"
              >
                {isUploading ? (
                  <>
                    <Loader2 className="w-5 h-5 animate-spin shrink-0" />
                    <span className="truncate">{uploadMessage}</span>
                  </>
                ) : 'Charger le document'}
              </button>
              {isUploading && (
                <p className="text-sm text-blue-600 mt-3 animate-pulse">
                  ⏳ Le traitement peut prendre jusqu'à 2 minutes. Veuillez ne pas quitter cette page.
                </p>
              )}
            </div>
          )}

          {/* Site web */}
          {activeTab === 'website' && (
            <div className="max-w-lg mx-auto">
              <p className="text-sm text-gray-500 mb-6">
                Entrez l'URL racine de votre site. Le crawler récupérera automatiquement jusqu'à <strong>20 pages</strong> du même domaine.
              </p>
              <div className="flex flex-col sm:flex-row gap-3">
                <div className="relative flex-1">
                  <Globe className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400 shrink-0" />
                  <input
                    type="url"
                    value={websiteUrl}
                    onChange={(e) => setWebsiteUrl(e.target.value)}
                    placeholder="https://www.monsite.com"
                    className={`w-full pl-9 pr-4 py-2.5 border rounded-xl text-sm focus:outline-none focus:ring-2 focus:border-transparent transition-all ${
                      urlCheck === null
                        ? 'border-gray-200 focus:ring-orange-400'
                        : urlCheck.scrapable
                          ? 'border-green-400 focus:ring-green-400'
                          : 'border-red-300 focus:ring-red-400'
                    }`}
                    disabled={isScrapingUrl}
                    onKeyDown={(e) => e.key === 'Enter' && handleWebsiteSubmit()}
                  />
                </div>
                <button
                  onClick={handleWebsiteSubmit}
                  disabled={!websiteUrl.trim() || isScrapingUrl || isCheckingUrl}
                  className="bg-orange-500 hover:bg-orange-600 disabled:opacity-50 text-white rounded-xl px-6 h-11 font-medium shadow-lg shadow-orange-500/20 transition-colors flex items-center gap-2 shrink-0"
                >
                  {isScrapingUrl ? (
                    <><Loader2 className="w-4 h-4 animate-spin" />Scraping…</>
                  ) : (
                    <><Globe className="w-4 h-4" />Scraper</>
                  )}
                </button>
              </div>

              <div className="mt-3 min-h-[2.5rem]">
                {isCheckingUrl && (
                  <p className="flex items-center gap-2 text-sm text-gray-400 animate-pulse">
                    <Loader2 className="w-4 h-4 animate-spin shrink-0" />
                    Analyse du site en cours…
                  </p>
                )}
                {!isCheckingUrl && urlCheck?.scrapable && (
                  <p className="flex items-center gap-2 text-sm text-green-600">
                    <CheckCircle2 className="w-4 h-4 shrink-0" />
                    {urlCheck.reason}
                  </p>
                )}
                {!isCheckingUrl && urlCheck && !urlCheck.scrapable && (
                  <div className="rounded-xl border border-amber-200 bg-amber-50 p-4 space-y-3">
                    <p className="flex items-start gap-2 text-sm text-amber-700">
                      <TriangleAlert className="w-4 h-4 mt-0.5 shrink-0" />
                      {urlCheck.reason}
                    </p>
                    <p className="text-xs text-amber-600 font-medium">Essayez une alternative :</p>
                    <div className="flex flex-wrap gap-2">
                      <button
                        onClick={() => setActiveTab('git')}
                        className="flex items-center gap-1.5 text-xs font-medium px-3 py-1.5 rounded-lg bg-purple-100 text-purple-700 hover:bg-purple-200 transition-colors"
                      >
                        <GitBranch className="w-3.5 h-3.5" />
                        Indexer un dépôt Git
                      </button>
                      <button
                        onClick={() => setActiveTab('file')}
                        className="flex items-center gap-1.5 text-xs font-medium px-3 py-1.5 rounded-lg bg-blue-100 text-blue-700 hover:bg-blue-200 transition-colors"
                      >
                        <FileUp className="w-3.5 h-3.5" />
                        Charger un fichier
                      </button>
                    </div>
                  </div>
                )}
                {isScrapingUrl && (
                  <p className="text-sm text-orange-600 animate-pulse">
                    ⏳ Le crawling peut prendre jusqu'à 2 minutes selon la taille du site.
                  </p>
                )}
              </div>
            </div>
          )}

          {/* Dépôt Git */}
          {activeTab === 'git' && (
            <div className="max-w-lg mx-auto">
              <p className="text-sm text-gray-500 mb-6">
                Indexez un dépôt <strong>public</strong> (GitHub, GitLab…) pour en extraire le contenu textuel (Markdown, HTML, TXT…). Utile quand le site bloque les crawlers.
              </p>
              <div className="flex flex-col sm:flex-row gap-3">
                <div className="relative flex-1">
                  <Link className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400 shrink-0" />
                  <input
                    type="url"
                    value={gitUrl}
                    onChange={(e) => setGitUrl(e.target.value)}
                    placeholder="https://github.com/organisation/mon-site.git"
                    className="w-full pl-9 pr-4 py-2.5 border border-gray-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-purple-400 focus:border-transparent transition-all"
                    disabled={isSubmittingGit}
                    onKeyDown={(e) => e.key === 'Enter' && handleGitSubmit()}
                  />
                </div>
                <button
                  onClick={handleGitSubmit}
                  disabled={!gitUrl.trim() || isSubmittingGit}
                  className="bg-purple-600 hover:bg-purple-700 disabled:opacity-50 text-white rounded-xl px-6 h-11 font-medium shadow-lg shadow-purple-500/20 transition-colors flex items-center gap-2 shrink-0"
                >
                  {isSubmittingGit ? (
                    <><Loader2 className="w-4 h-4 animate-spin" />Clonage…</>
                  ) : (
                    <><GitBranch className="w-4 h-4" />Indexer</>
                  )}
                </button>
              </div>
              {isSubmittingGit && (
                <p className="text-sm text-purple-600 mt-3 animate-pulse">
                  ⏳ Le clonage peut prendre jusqu'à 2 minutes selon la taille du dépôt.
                </p>
              )}
            </div>
          )}
        </div>
      </div>

      {/* Sources indexées */}
      <div className="space-y-4">
        <h3 className="text-xl font-semibold text-gray-800 px-2">Sources indexées</h3>
        {isLoading ? (
          <div className="bg-white rounded-2xl border border-gray-100 p-8 text-center">
            <Loader2 className="w-8 h-8 text-blue-500 animate-spin mx-auto" />
            <p className="text-gray-500 mt-2">Chargement des documents...</p>
          </div>
        ) : documents.length === 0 ? (
          <div className="bg-white rounded-2xl border border-gray-100 p-8 text-center">
            <p className="text-gray-500 italic">Aucun document pour le moment.</p>
          </div>
        ) : (
          <div className="grid gap-4">
            {documents.map((doc) => (
              <div
                key={doc.documentId}
                className="border-0 shadow-sm bg-white/50 backdrop-blur-sm hover:shadow-md transition-shadow rounded-2xl"
              >
                <div className="p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
                  <div className="flex items-center gap-4 min-w-0 w-full sm:w-auto">
                    <div className={`p-2 rounded-xl shrink-0 ${sourceBg(doc.contentType)}`}>
                      {sourceIcon(doc.contentType)}
                    </div>
                    <div className="min-w-0">
                      <h4 className="font-medium text-gray-900 truncate max-w-[200px] sm:max-w-[300px] md:max-w-md" title={doc.fileName ?? ''}>
                        {doc.fileName ?? doc.url ?? '–'}
                      </h4>
                      <div className="flex items-center gap-2 text-xs text-gray-500">
                        <span>{new Date(doc.createdAt).toLocaleDateString()}</span>
                        <span>•</span>
                        <span>{sourceLabel(doc)}</span>
                      </div>
                    </div>
                  </div>

                  <div className="flex flex-row items-center justify-between sm:justify-end w-full sm:w-auto gap-3">
                    {doc.status === 'INDEXED' ? (
                      <span className="flex items-center gap-1 text-green-600 bg-green-50 px-3 py-1 rounded-full text-[10px] sm:text-xs font-medium">
                        <CheckCircle2 className="w-3 h-3" />Prêt
                      </span>
                    ) : doc.status === 'FAILED' ? (
                      <span className="flex items-center gap-1 text-red-600 bg-red-50 px-3 py-1 rounded-full text-[10px] sm:text-xs font-medium">
                        <AlertCircle className="w-3 h-3" />Erreur
                      </span>
                    ) : (
                      <span className="flex items-center gap-1 text-blue-600 bg-blue-50 px-3 py-1 rounded-full text-[10px] sm:text-xs font-medium">
                        <Loader2 className="w-3 h-3 animate-spin" />Traitement
                      </span>
                    )}
                    <button
                      onClick={() => setDeleteConfirm(doc.documentId)}
                      className="text-red-500 hover:text-red-700 hover:bg-red-100 rounded-xl h-9 w-9 flex items-center justify-center transition-colors"
                      title="Supprimer"
                    >
                      <Trash2 className="w-4 h-4 sm:w-5 sm:h-5" />
                    </button>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Confirm delete dialog */}
      {deleteConfirm && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 backdrop-blur-sm">
          <div className="bg-white rounded-2xl shadow-2xl p-6 max-w-sm w-full mx-4">
            <h3 className="text-lg font-semibold text-gray-900 mb-2">Êtes-vous absolument sûr ?</h3>
            <p className="text-sm text-gray-500 mb-6">
              Cette action est irréversible. Le document et toutes ses données associées seront définitivement supprimés du chatbot.
            </p>
            <div className="flex gap-3 justify-end">
              <button
                onClick={() => setDeleteConfirm(null)}
                className="px-4 py-2 rounded-xl border border-gray-200 text-sm font-medium text-gray-700 hover:bg-gray-50 transition-colors"
              >
                Annuler
              </button>
              <button
                onClick={confirmDelete}
                className="px-4 py-2 rounded-xl bg-red-600 hover:bg-red-700 text-white text-sm font-medium transition-colors"
              >
                Supprimer
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default DocumentManager;
