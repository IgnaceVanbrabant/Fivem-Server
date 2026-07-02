import { StoreBrowser } from "@/components/store-browser";

export function generateMetadata({ params }: { params: { category: string } }) {
  const name = params.category.charAt(0).toUpperCase() + params.category.slice(1);
  return { title: `${name} · Store` };
}

export default function StoreCategoryPage({ params }: { params: { category: string } }) {
  return (
    <div className="space-y-6">
      <header>
        <h1 className="text-3xl font-bold capitalize">{params.category}</h1>
        <p className="text-muted-foreground">Browse items in this category.</p>
      </header>
      <StoreBrowser activeCategory={params.category} />
    </div>
  );
}
