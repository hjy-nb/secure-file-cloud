import { defineConfig,presetWind3 } from "unocss";
import presetIcons from "@unocss/preset-icons";

export default defineConfig({
    presets:[
        presetWind3(),
        presetIcons({
            scale: 1.2,
            extraProperties: {
                'display': 'inline-block',
                'vertical-align': 'middle',
            },
            warn: true,
        })
    ],
    shortcuts: {
        'full': 'w-full h-full',
        'fcic':'flex flex-col items-center',  //
        'fric':'flex flex-row items-center',
        'frjic':'flex flex-row justify-center items-center',
        'fljic':'flex flex-col justify-center items-center',
        'fl':'flex flex-col',
        'fr':'flex flex-row',
        'user-icon-div':'h-[30%] aspect-ratio-1/1 rounded-full border border-solid border-gray flex justify-center items-center',
        'user-div':'flex-1 bg-white rounded-lg flex flex-col',
        '':'',
        '':'',
        '':'',
        '':'',
    },
    theme: {
        colors: {
            p:'var(--primary-color, #166534)',
            s:'var(--secondary-color, #16a34a)',
            sc:'var(--shallow-color, #fafffb)',

            pf:'var(--primary-font-color, #fff)',
            swf:'var(--shallow-white-font-color, #F5F7FA)',
            sf:'var(--secondary-font-color, #000)',
            af:'var(--assistant-font-color, #9ca3af)',
        },
        fontSize: {
            nl:'var(--normal-font-size,1em)',
            nsl:'var(--secondary-font-size, 14px)',
            il:'var(--icon-font-size,1.5em)',
            ssl:'var(--pre-small-font-size, 12px)',
            sl:'var(--small-font-size, 10px)',
        }
    }
})