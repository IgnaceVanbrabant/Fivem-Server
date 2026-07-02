"use client";

import { useState } from "react";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Textarea } from "@/components/ui/textarea";

export default function StaffApplicationPage() {
  const [submitted, setSubmitted] = useState(false);

  return (
    <div className="mx-auto max-w-2xl space-y-6">
      <h1 className="text-3xl font-bold">Staff Application</h1>
      <p className="text-muted-foreground">
        Interested in helping run the city? Tell us about yourself. (Demo form — submissions are
        not persisted.)
      </p>
      <Card>
        <CardHeader>
          <CardTitle>Your application</CardTitle>
        </CardHeader>
        <CardContent>
          {submitted ? (
            <p className="rounded-md border border-emerald-500/40 bg-emerald-500/10 p-4 text-sm text-emerald-400" role="status">
              Thanks! Your application has been received (demo).
            </p>
          ) : (
            <form
              className="space-y-4"
              onSubmit={(e) => {
                e.preventDefault();
                setSubmitted(true);
              }}
            >
              <div className="space-y-1.5">
                <Label htmlFor="discord">Discord tag</Label>
                <Input id="discord" required />
              </div>
              <div className="space-y-1.5">
                <Label htmlFor="age">Age</Label>
                <Input id="age" type="number" min={16} required />
              </div>
              <div className="space-y-1.5">
                <Label htmlFor="why">Why do you want to join staff?</Label>
                <Textarea id="why" required />
              </div>
              <Button type="submit">Submit application</Button>
            </form>
          )}
        </CardContent>
      </Card>
    </div>
  );
}
