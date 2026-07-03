import type { Metadata } from "next";
import { IBM_Plex_Sans, JetBrains_Mono, Space_Grotesk } from "next/font/google";
import "./globals.css";
import { Providers } from "@/lib/providers";
import { SiteHeader } from "@/components/site-header";
import { SiteFooter } from "@/components/site-footer";

const displayFont = Space_Grotesk({
  variable: "--font-display-src",
  subsets: ["latin"],
});

const bodyFont = IBM_Plex_Sans({
  variable: "--font-body-src",
  weight: ["400", "500", "600", "700"],
  subsets: ["latin"],
});

const monoFont = JetBrains_Mono({
  variable: "--font-mono-src",
  subsets: ["latin"],
});

export const metadata: Metadata = {
  // Fictional demo domain — swap for the real origin at deployment.
  metadataBase: new URL("https://horizonrp.example.com"),
  title: {
    default: "HorizonRP — Serious FiveM Roleplay",
    template: "%s | HorizonRP",
  },
  description:
    "A serious-roleplay FiveM community with a player-driven economy, custom scripts and a staff team that actually answers tickets. Fictional portfolio demo — no real payments.",
  openGraph: {
    type: "website",
    siteName: "HorizonRP",
    title: "HorizonRP — Serious FiveM Roleplay",
    description:
      "A serious-roleplay FiveM community with a player-driven economy, custom scripts and responsive staff.",
  },
  twitter: {
    card: "summary_large_image",
    title: "HorizonRP — Serious FiveM Roleplay",
    description:
      "A serious-roleplay FiveM community with a player-driven economy, custom scripts and responsive staff.",
  },
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html
      lang="en"
      className={`${displayFont.variable} ${bodyFont.variable} ${monoFont.variable} h-full antialiased`}
    >
      <body className="flex min-h-screen flex-col">
        <Providers>
          <SiteHeader />
          <main id="main" className="flex-1">
            {children}
          </main>
          <SiteFooter />
        </Providers>
      </body>
    </html>
  );
}
