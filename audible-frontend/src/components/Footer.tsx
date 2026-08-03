const Footer = () => (
  <footer className="border-t border-slate-200 bg-white">
    <div className="mx-auto flex max-w-7xl flex-col gap-2 px-4 py-6 text-sm text-slate-500 md:flex-row md:items-center md:justify-between">
      <p>&copy; {new Date().getFullYear()} Audible. All rights reserved.</p>
      <div className="flex gap-4">
        <a href="#privacy" className="hover:text-brand-600">
          Privacy Policy
        </a>
        <a href="#terms" className="hover:text-brand-600">
          Terms of Use
        </a>
        <a href="#support" className="hover:text-brand-600">
          Support
        </a>
      </div>
    </div>
  </footer>
);

export default Footer;

